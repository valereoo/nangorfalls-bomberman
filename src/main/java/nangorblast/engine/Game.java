package nangorblast.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import nangorblast.controller.InputCommand;
import nangorblast.controller.PlayerCommand;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.attack.AnglerSmash;
import nangorblast.model.attack.AttackPattern;
import nangorblast.model.attack.BubbleAttack;
import nangorblast.model.attack.TailSplash;
import nangorblast.model.attack.Tsunami;
import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.BombFactory;
import nangorblast.model.bomb.BombType;
import nangorblast.model.bomb.Explosion;
import nangorblast.model.bomb.RemoteBomb;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.ChaseEnemy;
import nangorblast.model.entity.Enemy;
import nangorblast.model.entity.Leviathan;
import nangorblast.model.entity.PatrolEnemy;
import nangorblast.model.entity.Player;
import nangorblast.model.map.ExitTile;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.GateState;
import nangorblast.model.map.GateTile;
import nangorblast.model.map.MapLoader;
import nangorblast.model.map.SwitchTile;
import nangorblast.model.map.Tile;
import nangorblast.model.powerup.PowerUp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// State inti permainan Nangor Blast dengan ReentrantLock & Condition untuk sinkronisasi 5 loop paralel
// Bagian : Valereo
public class Game {
    private static final Logger log = LoggerFactory.getLogger(Game.class);
    public static final int INITIAL_TIMER_SECONDS = 300;
    public static final String DEFAULT_MAP_PATH = "config/map_blue_resort.txt";
    private static final double BOSS_COOLDOWN_SECONDS = 5.0;
    private static final double BOSS_VULNERABLE_SECONDS = 4.0;

    private final ReentrantLock stateLock = new ReentrantLock();
    private final Condition unpausedCondition = stateLock.newCondition();

    private GameMode mode;
    private String mapPath;
    private GameMap currentMap;
    private final List<Player> players = new ArrayList<>();
    private final Map<Player, BombType> selectedBombs = new HashMap<>();
    private final Map<Player, Position> spawnPositions = new HashMap<>();
    private final Map<Player, Double> moveCooldowns = new HashMap<>();

    private final Registry<Enemy> enemies = new Registry<>();
    private final Registry<Bomb> bombs = new Registry<>();
    private final Registry<Explosion> explosions = new Registry<>();
    private final Registry<PowerUp> powerUps = new Registry<>();
    private final ScoreManager scoreManager = new ScoreManager();
    private final CollisionManager collisionManager = new CollisionManager();
    private final BombFactory bombFactory = new BombFactory();
    private final MapLoader mapLoader = new MapLoader();
    private final GameContext context = new GameContext(this);
    private final Random random = new Random();

    // State mesin serangan Boss Leviathan (cooldown -> warning -> active -> vulnerable)
    private final List<AttackPattern> bossPatterns = List.of(new TailSplash(), new AnglerSmash(), new BubbleAttack(), new Tsunami());
    private AttackPattern activeBossPattern;
    private AttackPattern lastBossPattern;
    private String bossPhaseState = "COOLDOWN";
    private double bossStateTimer = 2.0;
    private double bossVulnerableTimer = 0.0;
    private int bossAttackActivationId = 0;
    private final Set<Position> bossWarningTiles = new HashSet<>();
    private final Set<Position> bossActiveAttackTiles = new HashSet<>();

    private int timer = INITIAL_TIMER_SECONDS;
    private volatile GameState gameState = GameState.MENU;
    private Consumer<GameState> stateListener;
    private volatile boolean godMode = false;
    private volatile boolean freezeEnemies = false;
    private volatile boolean freezeTimer = false;

    public Game() {
        this(GameMode.SINGLE, DEFAULT_MAP_PATH);
    }

    public Game(GameMode mode, String mapPath) {
        if (mode != null) {
            this.mode = mode;
        } else {
            this.mode = GameMode.SINGLE;
        }
        if (mapPath != null && !mapPath.isBlank()) {
            this.mapPath = mapPath;
        } else {
            this.mapPath = DEFAULT_MAP_PATH;
        }
    }

    // Muat file map lalu siapkan seluruh entitas dan state awal
    public void initialize() throws InvalidMapException {
        stateLock.lock();
        try {
            GameMap loaded = mapLoader.load(mapPath);
            initializeWithMap(loaded);
        } finally {
            stateLock.unlock();
        }
    }

    // Inisialisasi langsung memakai GameMap yang sudah jadi (enak juga buat unit test)
    public void initializeWithMap(GameMap map) {
        stateLock.lock();
        try {
            this.currentMap = map;
            this.currentMap.setOccupancy(this::isPositionOccupied);
            this.players.clear();
            this.selectedBombs.clear();
            this.spawnPositions.clear();
            this.moveCooldowns.clear();
            this.enemies.clear();
            this.bombs.clear();
            this.explosions.clear();
            this.powerUps.clear();
            this.scoreManager.reset();
            this.collisionManager.reset();
            this.timer = INITIAL_TIMER_SECONDS;
            resetBossAttackState();

            // Siapkan Player 1 (dan Player 2 jika mode COOP)
            Position p1Spawn = map.getPlayerSpawn().orElse(new Position(1, 1));
            addPlayer(p1Spawn);
            if (mode == GameMode.COOP) {
                Position p2Spawn = map.getPlayer2Spawn().orElse(findAlternateSpawn(map, p1Spawn));
                addPlayer(p2Spawn);
            }

            // Siapkan musuh biasa (campuran PatrolEnemy dan ChaseEnemy)
            List<Position> eSpawns = map.getEnemySpawns();
            for (int i = 0; i < eSpawns.size(); i++) {
                Position sp = eSpawns.get(i);
                List<Position> path = buildShortPatrolPath(map, sp);
                if (i % 2 == 0) {
                    enemies.add(new PatrolEnemy(sp, path));
                } else {
                    enemies.add(new ChaseEnemy(sp, path, 3));
                }
            }

            // Siapkan Boss Leviathan jika ada spawn boss
            Optional<Position> bossSpawn = map.getBossSpawn();
            if (bossSpawn.isPresent()) {
                enemies.add(new Leviathan(bossSpawn.get()));
            }

            setExitActive(false);
            setState(GameState.PLAYING);
            unpausedCondition.signalAll();
            log.info("Game dimulai: mode={}, map={}, players={}, enemies={}", mode, mapPath, players.size(), enemies.size());
        } finally {
            stateLock.unlock();
        }
    }

    private void addPlayer(Position spawn) {
        Player p = new Player(spawn);
        players.add(p);
        selectedBombs.put(p, BombType.NORMAL);
        spawnPositions.put(p, spawn);
        moveCooldowns.put(p, 0.0);
    }

    private void resetBossAttackState() {
        activeBossPattern = null;
        lastBossPattern = null;
        bossPhaseState = "COOLDOWN";
        bossStateTimer = 2.0;
        bossVulnerableTimer = 0.0;
        bossAttackActivationId = 0;
        bossWarningTiles.clear();
        bossActiveAttackTiles.clear();
    }

    private Position findAlternateSpawn(GameMap map, Position p1Spawn) {
        for (Direction d : Direction.values()) {
            Position cand = p1Spawn.move(d);
            if (map.isWalkable(cand)) {
                return cand;
            }
        }
        return p1Spawn;
    }

    private List<Position> buildShortPatrolPath(GameMap map, Position start) {
        List<Position> path = new ArrayList<>();
        path.add(start);
        Direction[] dirs = new Direction[]{Direction.RIGHT, Direction.LEFT, Direction.DOWN, Direction.UP};
        for (Direction d : dirs) {
            Position p1 = start.move(d);
            if (map.isWalkable(p1)) {
                path.add(p1);
                Position p2 = p1.move(d);
                if (map.isWalkable(p2)) {
                    path.add(p2);
                }
                break;
            }
        }
        return path;
    }

    public void restart() throws InvalidMapException {
        initialize();
    }

    public void pause() {
        stateLock.lock();
        try {
            if (gameState == GameState.PLAYING) {
                setState(GameState.PAUSED);
                log.info("Game dijeda.");
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void resume() {
        stateLock.lock();
        try {
            if (gameState == GameState.PAUSED) {
                setState(GameState.PLAYING);
                unpausedCondition.signalAll();
                log.info("Game dilanjutkan.");
            }
        } finally {
            stateLock.unlock();
        }
    }

    // Dipanggil oleh thread loop saat PAUSED biar tidak membakar CPU
    public void waitIfPaused() throws InterruptedException {
        stateLock.lock();
        try {
            while (gameState == GameState.PAUSED) {
                unpausedCondition.await();
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void signalStop() {
        stateLock.lock();
        try {
            unpausedCondition.signalAll();
        } finally {
            stateLock.unlock();
        }
    }

    // Proses satu perintah aksi dari PlayerActionLoop
    public void handleCommand(PlayerCommand cmd) {
        if (cmd == null) {
            return;
        }
        stateLock.lock();
        try {
            if (cmd.getCommand() == InputCommand.PAUSE) {
                if (gameState == GameState.PLAYING) {
                    setState(GameState.PAUSED);
                } else if (gameState == GameState.PAUSED) {
                    setState(GameState.PLAYING);
                    unpausedCondition.signalAll();
                }
                return;
            }
            if (gameState != GameState.PLAYING || currentMap == null) {
                return;
            }
            Player player = findPlayer(cmd.getPlayerId());
            if (player == null || !player.isAlive()) {
                return;
            }

            InputCommand action = cmd.getCommand();
            if (action == InputCommand.MOVE_UP) {
                tryMovePlayer(player, Direction.UP);
            } else if (action == InputCommand.MOVE_DOWN) {
                tryMovePlayer(player, Direction.DOWN);
            } else if (action == InputCommand.MOVE_LEFT) {
                tryMovePlayer(player, Direction.LEFT);
            } else if (action == InputCommand.MOVE_RIGHT) {
                tryMovePlayer(player, Direction.RIGHT);
            } else if (action == InputCommand.PLACE_BOMB) {
                tryPlaceBomb(player);
            } else if (action == InputCommand.SELECT_NORMAL) {
                selectedBombs.put(player, BombType.NORMAL);
            } else if (action == InputCommand.SELECT_PUMPED) {
                selectedBombs.put(player, BombType.PUMPED);
            } else if (action == InputCommand.SELECT_REMOTE) {
                if (player.isRemoteUnlocked()) {
                    selectedBombs.put(player, BombType.REMOTE);
                }
            } else if (action == InputCommand.DETONATE) {
                detonateRemoteBombs(player);
            } else if (action == InputCommand.KICK_BOMB) {
                tryKickBomb(player);
            }
            checkGameOver();
        } finally {
            stateLock.unlock();
        }
    }

    private void tryMovePlayer(Player player, Direction dir) {
        player.setDirection(dir);
        double cd = moveCooldowns.getOrDefault(player, 0.0);
        if (cd > 0.0) {
            return;
        }
        Position next = player.getPosition().move(dir);
        if (!currentMap.isWalkable(next)) {
            return;
        }
        for (Bomb b : bombs.activeItems()) {
            if (b.isActive() && !b.isExploded() && next.equals(b.getPosition())) {
                return;
            }
        }
        player.moveTo(next);

        // Terapkan pengali kecepatan tile (WaterTile = 0.5 sehingga lebih lambat)
        Tile tile = currentMap.getTile(next);
        double effectiveSpeed = Math.max(0.5, player.getSpeed() * tile.speedModifier());
        moveCooldowns.put(player, 1.0 / effectiveSpeed);

        // Jika masuk SwitchTile, langsung balik kondisi semua Gate
        if (tile instanceof SwitchTile sw) {
            sw.trigger();
        }
    }

    private void tryPlaceBomb(Player player) {
        if (!player.canPlaceBomb()) {
            return;
        }
        Position pos = player.getPosition();
        for (Bomb b : bombs.activeItems()) {
            if (b.isActive() && !b.isExploded() && pos.equals(b.getPosition())) {
                return;
            }
        }
        BombType type = selectedBombs.getOrDefault(player, BombType.NORMAL);
        if (type == BombType.REMOTE && !player.isRemoteUnlocked()) {
            type = BombType.NORMAL;
        }
        Bomb bomb = bombFactory.createBomb(type, pos, player);
        bombs.add(bomb);
        player.onBombPlaced();
    }

    private void detonateRemoteBombs(Player player) {
        for (Bomb b : bombs.activeItems()) {
            if (b instanceof RemoteBomb rb && rb.getOwner() == player && !rb.isExploded()) {
                rb.detonate();
            }
        }
    }

    // Bonus B02: tendang bom tepat di depan arah hadap pemain jika masih punya kuota kick
    private void tryKickBomb(Player player) {
        if (player.getKickQuota() <= 0) {
            return;
        }
        Position front = player.getPosition().move(player.getDirection());
        for (Bomb b : bombs.activeItems()) {
            if (b.isActive() && !b.isExploded() && front.equals(b.getPosition())) {
                if (player.consumeKickQuota()) {
                    b.kick(player.getDirection());
                }
                break;
            }
        }
    }

    public void updatePlayers(double dt) {
        stateLock.lock();
        try {
            if (gameState != GameState.PLAYING) {
                return;
            }
            double safeDt = Math.max(0.0, dt);
            for (Player p : players) {
                p.update(safeDt);
                double cd = moveCooldowns.getOrDefault(p, 0.0);
                if (cd > 0.0) {
                    moveCooldowns.put(p, Math.max(0.0, cd - safeDt));
                }
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void updateEnemies(double dt) {
        stateLock.lock();
        try {
            if (gameState != GameState.PLAYING || currentMap == null) {
                return;
            }
            double safeDt = Math.max(0.0, dt);
            if (freezeEnemies) {
                // Tetap jalankan animasi serangan boss yang dipicu manual dari debug panel saat freeze aktif
                if (!"COOLDOWN".equals(bossPhaseState) || bossVulnerableTimer > 0.0) {
                    BossEnemy boss = findBoss();
                    if (boss != null && boss.isAlive()) {
                        updateBossAttackMachine(boss, safeDt);
                    }
                }
                return;
            }
            for (Enemy e : enemies.activeItems()) {
                if (!e.isAlive()) {
                    continue;
                }
                e.update(safeDt, currentMap, players);
                if (e instanceof BossEnemy boss) {
                    updateBossAttackMachine(boss, safeDt);
                }
            }
            enemies.cleanInactive();
        } finally {
            stateLock.unlock();
        }
    }

    // Atur siklus serangan 4 pola Boss Leviathan: COOLDOWN -> WARNING (1s) -> ACTIVE -> VULNERABLE (4s)
    private void updateBossAttackMachine(BossEnemy boss, double dt) {
        if (bossVulnerableTimer > 0.0) {
            bossVulnerableTimer = Math.max(0.0, bossVulnerableTimer - dt);
        }
        AttackPattern.AttackGridQuery gridQuery = createAttackGridQuery();
        int phase = getBossPhase(boss);

        if ("COOLDOWN".equals(bossPhaseState)) {
            bossWarningTiles.clear();
            bossActiveAttackTiles.clear();
            bossStateTimer -= dt;
            if (bossStateTimer <= 0.0) {
                Player target = context.nearestPlayer(boss.getPosition());
                if (target != null) {
                    AttackPattern chosen = chooseBossAttack(boss, target, gridQuery);
                    if (chosen != null) {
                        activeBossPattern = chosen;
                        lastBossPattern = chosen;
                        lockBossPatternTarget(chosen, boss, target, phase, gridQuery);
                        bossPhaseState = "WARNING";
                        bossStateTimer = chosen.getWarningDurationSeconds();
                        bossWarningTiles.clear();
                        bossWarningTiles.addAll(chosen.getAffectedTiles(boss.getPosition(), boss.getDirection(), phase, gridQuery));
                    } else {
                        bossStateTimer = 1.0;
                    }
                } else {
                    bossStateTimer = 1.0;
                }
            }
        } else if ("WARNING".equals(bossPhaseState)) {
            bossStateTimer -= dt;
            if (bossStateTimer <= 0.0 && activeBossPattern != null) {
                bossPhaseState = "ACTIVE";
                bossStateTimer = activeBossPattern.getActiveDurationSeconds(phase);
                bossAttackActivationId++;
                bossWarningTiles.clear();
                bossActiveAttackTiles.clear();
                bossActiveAttackTiles.addAll(activeBossPattern.getAffectedTiles(boss.getPosition(), boss.getDirection(), phase, gridQuery));
            }
        } else if ("ACTIVE".equals(bossPhaseState)) {
            if (activeBossPattern != null) {
                activeBossPattern.updateAttack(dt, phase, boss.getPosition(), boss.getDirection(), gridQuery);
                bossActiveAttackTiles.clear();
                bossActiveAttackTiles.addAll(activeBossPattern.getAffectedTiles(boss.getPosition(), boss.getDirection(), phase, gridQuery));
            }
            bossStateTimer -= dt;
            if (bossStateTimer <= 0.0 || (activeBossPattern != null && activeBossPattern.isFinished())) {
                if (activeBossPattern != null && activeBossPattern.triggersVulnerabilityOnFinish()) {
                    bossVulnerableTimer = BOSS_VULNERABLE_SECONDS;
                }
                bossActiveAttackTiles.clear();
                bossWarningTiles.clear();
                bossPhaseState = "COOLDOWN";
                bossStateTimer = BOSS_COOLDOWN_SECONDS;
            }
        }
    }

    private AttackPattern chooseBossAttack(BossEnemy boss, Player target, AttackPattern.AttackGridQuery grid) {
        List<AttackPattern> usable = new ArrayList<>();
        for (AttackPattern pattern : bossPatterns) {
            if (pattern.canUse(boss.getPosition(), boss.getDirection(), target.getPosition(), grid)) {
                usable.add(pattern);
            }
        }
        if (usable.isEmpty()) {
            return null;
        }
        if (usable.size() > 1 && lastBossPattern != null) {
            usable.remove(lastBossPattern);
        }
        return usable.get(random.nextInt(usable.size()));
    }

    private AttackPattern.AttackGridQuery createAttackGridQuery() {
        return new AttackPattern.AttackGridQuery() {
            @Override
            public int getWidth() {
                return currentMap.getWidth();
            }

            @Override
            public int getHeight() {
                return currentMap.getHeight();
            }

            @Override
            public boolean isBlockingAttack(Position pos) {
                if (!currentMap.isInside(pos)) {
                    return true;
                }
                return currentMap.blockAt(pos).isPresent();
            }

            @Override
            public boolean isInsideArena(Position pos) {
                return currentMap.isInside(pos);
            }
        };
    }

    public void updateBombsAndMap(double dt) {
        stateLock.lock();
        try {
            if (gameState != GameState.PLAYING || currentMap == null) {
                return;
            }
            double safeDt = Math.max(0.0, dt);
            Explosion.ExplosionGridQuery explosionQuery = createExplosionGridQuery();

            for (Bomb b : bombs.activeItems()) {
                b.update(safeDt);
                b.updateMovement(safeDt, pos -> currentMap.isWalkable(pos) && !isPositionOccupied(pos));
                if (b.isExploded()) {
                    Explosion exp = b.explode();
                    if (exp != null) {
                        exp.computeSpread(explosionQuery);
                        explosions.add(exp);
                    }
                    b.deactivate();
                }
            }

            for (Explosion exp : explosions.activeItems()) {
                exp.update(safeDt);
                if (exp.isExpired()) {
                    exp.deactivate();
                }
            }

            currentMap.update(safeDt);
            collisionManager.resolve(this);

            bombs.cleanInactive();
            explosions.cleanInactive();
            powerUps.cleanInactive();
            enemies.cleanInactive();

            checkGameOver();
        } finally {
            stateLock.unlock();
        }
    }

    private Explosion.ExplosionGridQuery createExplosionGridQuery() {
        return new Explosion.ExplosionGridQuery() {
            @Override
            public boolean isInsideMap(Position pos) {
                return currentMap.isInside(pos);
            }

            @Override
            public boolean isClosedGate(Position pos) {
                if (!currentMap.isInside(pos)) {
                    return false;
                }
                Tile tile = currentMap.getTile(pos);
                if (tile instanceof GateTile gate) {
                    return gate.getState() == GateState.CLOSED;
                }
                return false;
            }

            @Override
            public Block getBlockAt(Position pos) {
                return currentMap.blockAt(pos).orElse(null);
            }

            @Override
            public void destroyBlock(Position pos, Block block) {
                if (block instanceof DestructibleBlock db) {
                    db.deactivate();
                    Optional<PowerUp> hidden = db.releasePowerUp();
                    if (hidden.isPresent()) {
                        powerUps.add(hidden.get());
                    }
                }
            }
        };
    }

    public void decrementTimer() {
        stateLock.lock();
        try {
            if (gameState != GameState.PLAYING || freezeTimer) {
                return;
            }
            if (timer > 0) {
                timer--;
            }
            checkGameOver();
        } finally {
            stateLock.unlock();
        }
    }

    // Beri damage ke player lalu respawn ke titik aman kalau masih punya nyawa
    public void damagePlayer(Player p) {
        if (godMode || p == null || !p.isAlive() || p.isInvulnerable()) {
            return;
        }
        p.takeDamage(1);
        if (p.isAlive()) {
            Position spawn = spawnPositions.getOrDefault(p, new Position(1, 1));
            p.moveTo(findSafeRespawn(spawn));
        }
    }

    // === Helper Debug / Admin Mode (tekan F12 saat uji coba atau demo) ===
    public void setGodMode(boolean enabled) {
        this.godMode = enabled;
    }

    public boolean isGodMode() {
        return godMode;
    }

    public void setFreezeEnemies(boolean enabled) {
        this.freezeEnemies = enabled;
    }

    public boolean isFreezeEnemies() {
        return freezeEnemies;
    }

    public void setFreezeTimer(boolean enabled) {
        this.freezeTimer = enabled;
    }

    public boolean isFreezeTimer() {
        return freezeTimer;
    }

    public void debugMaxPowerUps() {
        stateLock.lock();
        try {
            for (Player p : players) {
                p.unlockRemote();
                for (int i = 0; i < 5; i++) {
                    p.increaseBombCapacity();
                    p.increaseBlastRange();
                    p.increaseSpeed(1.0);
                    p.addLife();
                }
                p.addKickQuota(5);
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void debugAddKick() {
        stateLock.lock();
        try {
            for (Player p : players) {
                p.addKickQuota(Player.KICK_QUOTA_PER_PICKUP);
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void debugMakeBossVulnerable() {
        stateLock.lock();
        try {
            bossVulnerableTimer = BOSS_VULNERABLE_SECONDS;
        } finally {
            stateLock.unlock();
        }
    }

    // Paksa Boss langsung melancarkan salah satu dari 4 pola serangan (0=TailSplash, 1=AnglerSmash, 2=BubbleAttack, 3=Tsunami)
    public void debugTriggerBossAttack(int patternIndex) {
        stateLock.lock();
        try {
            BossEnemy boss = findBoss();
            if (boss == null || !boss.isAlive() || currentMap == null) {
                return;
            }
            if (patternIndex < 0 || patternIndex >= bossPatterns.size()) {
                return;
            }
            Player target = context.nearestPlayer(boss.getPosition());
            if (target == null || target.getPosition() == null) {
                return;
            }
            AttackPattern chosen = bossPatterns.get(patternIndex);
            AttackPattern.AttackGridQuery gridQuery = createAttackGridQuery();
            int phase = getBossPhase(boss);
            activeBossPattern = chosen;
            lastBossPattern = chosen;
            lockBossPatternTarget(chosen, boss, target, phase, gridQuery);
            bossPhaseState = "WARNING";
            bossStateTimer = chosen.getWarningDurationSeconds();
            bossActiveAttackTiles.clear();
            bossWarningTiles.clear();
            bossWarningTiles.addAll(chosen.getAffectedTiles(boss.getPosition(), boss.getDirection(), phase, gridQuery));
        } finally {
            stateLock.unlock();
        }
    }

    private void lockBossPatternTarget(AttackPattern chosen, BossEnemy boss, Player target, int phase, AttackPattern.AttackGridQuery gridQuery) {
        if (chosen instanceof Tsunami tsunami) {
            boolean preferHorizontal = Math.abs(target.getPosition().getY() - boss.getPosition().getY()) <= Math.abs(target.getPosition().getX() - boss.getPosition().getX());
            tsunami.lockTargetWithPhase(phase, boss.getPosition(), target.getPosition(), gridQuery, preferHorizontal);
        } else {
            chosen.lockTarget(boss.getPosition(), boss.getDirection(), target.getPosition(), gridQuery);
        }
    }

    public AttackPattern getActiveBossPattern() {
        return activeBossPattern;
    }

    public void debugDamageBoss(int amount) {
        stateLock.lock();
        try {
            BossEnemy boss = findBoss();
            if (boss != null && boss.isAlive()) {
                boss.takeDamage(amount);
                if (!boss.isAlive()) {
                    boss.deactivate();
                    onEnemyDefeated(boss);
                }
                checkGameOver();
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void debugKillNormalEnemies() {
        stateLock.lock();
        try {
            for (Enemy e : enemies.activeItems()) {
                if (!(e instanceof BossEnemy) && e.isAlive()) {
                    e.takeDamage(999);
                    e.deactivate();
                    onEnemyDefeated(e);
                }
            }
            enemies.cleanInactive();
            checkGameOver();
        } finally {
            stateLock.unlock();
        }
    }

    public void debugToggleGates() {
        stateLock.lock();
        try {
            if (currentMap != null) {
                currentMap.toggleGates();
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void debugTeleportToExit() {
        stateLock.lock();
        try {
            if (currentMap != null && currentMap.getExitPosition().isPresent() && !players.isEmpty()) {
                players.get(0).moveTo(currentMap.getExitPosition().get());
                checkGameOver();
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void debugForceLose() {
        stateLock.lock();
        try {
            setState(GameState.LOSE);
        } finally {
            stateLock.unlock();
        }
    }

    private Position findSafeRespawn(Position preferred) {
        if (currentMap == null || currentMap.isWalkable(preferred)) {
            return preferred;
        }
        for (Direction d : Direction.values()) {
            Position cand = preferred.move(d);
            if (currentMap.isWalkable(cand)) {
                return cand;
            }
        }
        return preferred;
    }

    public void onEnemyDefeated(Enemy e) {
        scoreManager.onEnemyDefeated(e);
        if (e instanceof BossEnemy) {
            bossWarningTiles.clear();
            bossActiveAttackTiles.clear();
            bossVulnerableTimer = 0.0;
        }
    }

    // Cek syarat WIN (seluruh musuh & Boss kalah + minimal 1 player aktif di Exit) dan LOSE (semua player mati atau timer habis)
    public void checkGameOver() {
        stateLock.lock();
        try {
            if (gameState != GameState.PLAYING) {
                return;
            }

            boolean allPlayersDead = true;
            for (Player p : players) {
                if (p.isAlive()) {
                    allPlayersDead = false;
                    break;
                }
            }
            if (allPlayersDead || timer <= 0) {
                setState(GameState.LOSE);
                return;
            }

            boolean allEnemiesDefeated = areAllEnemiesDefeated();
            setExitActive(allEnemiesDefeated);

            if (allEnemiesDefeated && currentMap != null && currentMap.getExitPosition().isPresent()) {
                Position exitPos = currentMap.getExitPosition().get();
                for (Player p : players) {
                    if (p.isAlive() && exitPos.equals(p.getPosition())) {
                        scoreManager.applyWinBonus(p, timer);
                        setState(GameState.WIN);
                        return;
                    }
                }
            }
        } finally {
            stateLock.unlock();
        }
    }

    public boolean areAllEnemiesDefeated() {
        for (Enemy e : enemies.activeItems()) {
            if (e.isAlive()) {
                return false;
            }
        }
        return true;
    }

    private void setExitActive(boolean active) {
        if (currentMap != null && currentMap.getExitPosition().isPresent()) {
            Tile tile = currentMap.getTile(currentMap.getExitPosition().get());
            if (tile instanceof ExitTile exitTile) {
                exitTile.setActive(active);
            }
        }
    }

    private boolean isPositionOccupied(Position pos) {
        for (Player p : players) {
            if (p.isAlive() && pos.equals(p.getPosition())) {
                return true;
            }
        }
        for (Enemy e : enemies.activeItems()) {
            if (e.isAlive() && pos.equals(e.getPosition())) {
                return true;
            }
        }
        for (Bomb b : bombs.activeItems()) {
            if (b.isActive() && !b.isExploded() && pos.equals(b.getPosition())) {
                return true;
            }
        }
        return false;
    }

    private Player findPlayer(int playerId) {
        int index = playerId - 1;
        if (index >= 0 && index < players.size()) {
            return players.get(index);
        }
        return null;
    }

    private void setState(GameState next) {
        this.gameState = next;
        if (stateListener != null) {
            stateListener.accept(next);
        }
    }

    public void setStateListener(Consumer<GameState> stateListener) {
        this.stateListener = stateListener;
    }

    public void setMode(GameMode mode) {
        if (mode != null) {
            this.mode = mode;
        }
    }

    public void setMapPath(String mapPath) {
        if (mapPath != null && !mapPath.isBlank()) {
            this.mapPath = mapPath;
        }
    }

    public GameMode getMode() {
        return mode;
    }

    public String getMapPath() {
        return mapPath;
    }

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public BombType getSelectedBombType(Player player) {
        return selectedBombs.getOrDefault(player, BombType.NORMAL);
    }

    public Registry<Enemy> getEnemies() {
        return enemies;
    }

    public Registry<Bomb> getBombs() {
        return bombs;
    }

    public Registry<Explosion> getExplosions() {
        return explosions;
    }

    public Registry<PowerUp> getPowerUps() {
        return powerUps;
    }

    public BossEnemy findBoss() {
        for (Enemy e : enemies.activeItems()) {
            if (e instanceof BossEnemy boss && boss.isAlive()) {
                return boss;
            }
        }
        return null;
    }

    public int getBossPhase(BossEnemy boss) {
        if (boss == null) {
            return 1;
        }
        if (boss.getHealth() <= boss.getMaxHealth() / 2) {
            return 2;
        }
        return 1;
    }

    public boolean isBossVulnerable() {
        return bossVulnerableTimer > 0.0;
    }

    public int getBossAttackActivationId() {
        return bossAttackActivationId;
    }

    public Set<Position> getBossWarningTiles() {
        return Collections.unmodifiableSet(new HashSet<>(bossWarningTiles));
    }

    public Set<Position> getBossActiveAttackTiles() {
        return Collections.unmodifiableSet(new HashSet<>(bossActiveAttackTiles));
    }

    public int getScore() {
        return scoreManager.getScore();
    }

    public int getTimer() {
        return timer;
    }

    public GameState getGameState() {
        return gameState;
    }

    public GameContext getContext() {
        return context;
    }
}
