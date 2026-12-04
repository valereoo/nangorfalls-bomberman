package nangorblast.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import nangorblast.controller.GameController;
import nangorblast.controller.InputHandler;
import nangorblast.controller.PlayerCommand;
import nangorblast.engine.Game;
import nangorblast.engine.GameState;
import nangorblast.exception.InvalidInputException;
import nangorblast.model.attack.AnglerSmash;
import nangorblast.model.attack.AttackPattern;
import nangorblast.model.attack.BubbleAttack;
import nangorblast.model.attack.Tsunami;
import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.BombType;
import nangorblast.model.bomb.Explosion;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.ChaseEnemy;
import nangorblast.model.entity.ChaseState;
import nangorblast.model.entity.Enemy;
import nangorblast.model.entity.Player;
import nangorblast.model.map.ExitTile;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.GateState;
import nangorblast.model.map.GateTile;
import nangorblast.model.map.SwitchTile;
import nangorblast.model.map.Tile;
import nangorblast.model.map.WaterTile;
import nangorblast.model.powerup.PowerUp;
import nangorblast.model.powerup.PowerUpType;

// Panel utama untuk menggambar grid arena 14x10 Blue Resort, sprite entitas, efek, dan input keyboard
// Bagian : Valereo
public class GamePanel extends JPanel {
    public static final int TILE_SIZE = 48;

    private final SpriteRegistry sprites;
    private final HudPanel hudPanel;
    private GameController controller;
    private volatile Game latestGame;
    private long frameTick = 0;
    private GameState endAnimState = null;
    private double endAnimProgress = 0.0;
    private Timer endAnimTimer;

    public GamePanel(SpriteRegistry sprites, HudPanel hudPanel) {
        this.sprites = sprites;
        this.hudPanel = hudPanel;
        setPreferredSize(new Dimension(14 * TILE_SIZE, 10 * TILE_SIZE));
        setBackground(new Color(14, 18, 28));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (controller == null) {
                    return;
                }
                InputHandler handler = controller.getInputHandler();
                try {
                    PlayerCommand cmd = handler.translate(e);
                    controller.handleInput(cmd);
                } catch (InvalidInputException ignored) {
                    // Tombol tidak terdaftar sudah dicatat oleh InputHandler
                }
            }
        });
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    // Mulai animasi singkat saat WIN (masuk portal exit) atau LOSE (animasi kalah) sebelum pindah ke GameOverView
    public void startEndSequence(GameState state, int durationMs) {
        clearEndSequence();
        this.endAnimState = state;
        this.endAnimProgress = 0.0;
        long startTime = System.currentTimeMillis();
        int safeDuration = Math.max(200, durationMs);
        endAnimTimer = new Timer(25, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            endAnimProgress = Math.min(1.0, (double) elapsed / safeDuration);
            repaint();
            if (endAnimProgress >= 1.0 && endAnimTimer != null) {
                endAnimTimer.stop();
            }
        });
        endAnimTimer.start();
        repaint();
    }

    public void clearEndSequence() {
        if (endAnimTimer != null) {
            endAnimTimer.stop();
            endAnimTimer = null;
        }
        this.endAnimState = null;
        this.endAnimProgress = 0.0;
    }

    // Dipanggil oleh RenderLoop; jalankan repaint dan update HUD di Event Dispatch Thread
    public void render(Game game) {
        this.latestGame = game;
        SwingUtilities.invokeLater(() -> {
            if (game != null && game.getGameState() == GameState.PLAYING) {
                frameTick++;
            }
            if (hudPanel != null && game != null) {
                hudPanel.update(game);
            }
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Gambar background malam pixel-art di belakang arena game
        Image bgImg = sprites.get("menu_bg");
        if (bgImg != null) {
            int panelW = getWidth();
            int panelH = getHeight();
            int imgW = bgImg.getWidth(this);
            int imgH = bgImg.getHeight(this);
            if (imgW > 0 && imgH > 0) {
                double scale = Math.max((double) panelW / imgW, (double) panelH / imgH);
                int drawW = (int) Math.ceil(imgW * scale);
                int drawH = (int) Math.ceil(imgH * scale);
                g2.drawImage(bgImg, (panelW - drawW) / 2, (panelH - drawH) / 2, drawW, drawH, this);
            } else {
                g2.drawImage(bgImg, 0, 0, panelW, panelH, this);
            }
            g2.setColor(new Color(10, 16, 28, 105));
            g2.fillRect(0, 0, panelW, panelH);
        }

        Game game = latestGame;
        if (game == null || game.getCurrentMap() == null) {
            return;
        }

        GameMap map = game.getCurrentMap();
        int offsetX = Math.max(0, (getWidth() - map.getWidth() * TILE_SIZE) / 2);
        int offsetY = Math.max(0, (getHeight() - map.getHeight() * TILE_SIZE) / 2);

        List<Player> players = game.getPlayers();
        List<Enemy> enemies = game.getEnemies().activeItems();
        List<Bomb> bombs = game.getBombs().activeItems();
        List<Explosion> explosions = game.getExplosions().activeItems();
        List<PowerUp> powerUps = game.getPowerUps().activeItems();
        int anim2 = (int) ((frameTick / 15) % 2);
        int anim3 = (int) ((frameTick / 10) % 3) + 1;

        // 1. Gambar seluruh tile dasar
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Position pos = new Position(x, y);
                Tile tile = map.getTile(pos);
                int px = offsetX + x * TILE_SIZE;
                int py = offsetY + y * TILE_SIZE;
                String tileKey = resolveTileSpriteKey(tile, anim2);
                g2.drawImage(sprites.get(tileKey), px, py, TILE_SIZE, TILE_SIZE, this);

                Optional<Block> blockOpt = map.blockAt(pos);
                if (blockOpt.isPresent()) {
                    Block block = blockOpt.get();
                    String blockKey = "block_indestructible";
                    if (block instanceof DestructibleBlock) {
                        blockKey = "block_destructible";
                    }
                    g2.drawImage(sprites.get(blockKey), px, py, TILE_SIZE, TILE_SIZE, this);
                }
            }
        }

        // 2. Gambar Power-Up di lantai
        for (PowerUp pu : powerUps) {
            if (pu.isActive() && !pu.isCollected() && pu.getPosition() != null) {
                int px = offsetX + pu.getPosition().getX() * TILE_SIZE;
                int py = offsetY + pu.getPosition().getY() * TILE_SIZE;
                g2.drawImage(sprites.get(resolvePowerUpKey(pu.getType())), px, py, TILE_SIZE, TILE_SIZE, this);
            }
        }

        // 3. Gambar tile peringatan (WARNING) & serangan aktif Boss Leviathan
        Set<Position> warningTiles = game.getBossWarningTiles();
        String warnKey = "warning_marker";
        if (anim2 == 1) {
            warnKey = "warning_marker_2";
        }
        for (Position pos : warningTiles) {
            int px = offsetX + pos.getX() * TILE_SIZE;
            int py = offsetY + pos.getY() * TILE_SIZE;
            g2.drawImage(sprites.get(warnKey), px, py, TILE_SIZE, TILE_SIZE, this);
        }

        Set<Position> attackTiles = game.getBossActiveAttackTiles();
        BossEnemy activeBoss = game.findBoss();
        Position bossPos = null;
        if (activeBoss != null) {
            bossPos = activeBoss.getPosition();
        }
        for (Position pos : attackTiles) {
            int px = offsetX + pos.getX() * TILE_SIZE;
            int py = offsetY + pos.getY() * TILE_SIZE;
            String atkKey = resolveBossAttackKey(game.getActiveBossPattern(), pos, attackTiles, bossPos, anim2);
            g2.drawImage(sprites.get(atkKey), px, py, TILE_SIZE, TILE_SIZE, this);
        }

        // 4. Gambar Bom aktif
        for (Bomb b : bombs) {
            if (b.isActive() && !b.isExploded() && b.getPosition() != null) {
                int px = offsetX + b.getPosition().getX() * TILE_SIZE;
                int py = offsetY + b.getPosition().getY() * TILE_SIZE;
                g2.drawImage(sprites.get(resolveBombKey(b.getType(), anim3)), px, py, TILE_SIZE, TILE_SIZE, this);
            }
        }

        // 5. Gambar Ledakan aktif
        for (Explosion exp : explosions) {
            if (!exp.isActive() || exp.isExpired()) {
                continue;
            }
            Position center = exp.getPosition();
            List<Position> expTiles = exp.getAffectedTiles();
            for (Position pos : expTiles) {
                int px = offsetX + pos.getX() * TILE_SIZE;
                int py = offsetY + pos.getY() * TILE_SIZE;
                String expKey = resolveExplosionKey(center, pos, expTiles, anim3);
                g2.drawImage(sprites.get(expKey), px, py, TILE_SIZE, TILE_SIZE, this);
            }
        }

        // 6. Gambar Musuh & Boss Leviathan
        for (Enemy e : enemies) {
            if (!e.isAlive() || e.getPosition() == null) {
                continue;
            }
            int px = offsetX + e.getPosition().getX() * TILE_SIZE;
            int py = offsetY + e.getPosition().getY() * TILE_SIZE;
            String enemyKey = resolveEnemyKey(e, game.isBossVulnerable(), anim2);
            g2.drawImage(sprites.get(enemyKey), px, py, TILE_SIZE, TILE_SIZE, this);
        }

        // 7. Gambar Player 1 (dan Player 2 jika Co-op) termasuk animasi masuk portal WIN atau kalah LOSE
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p.getPosition() == null) {
                continue;
            }
            int px = offsetX + p.getPosition().getX() * TILE_SIZE;
            int py = offsetY + p.getPosition().getY() * TILE_SIZE;
            String pPrefix = "player_1";
            if (i == 1) {
                pPrefix = "player_2";
            }

            if (endAnimState == GameState.LOSE) {
                String deathKey = pPrefix + "_death_1";
                if (endAnimProgress >= 0.45) {
                    deathKey = pPrefix + "_death_2";
                }
                g2.drawImage(sprites.get(deathKey), px, py, TILE_SIZE, TILE_SIZE, this);
                continue;
            }

            if (!p.isAlive()) {
                continue;
            }

            if (endAnimState == GameState.WIN) {
                // Efek portal menyala dan player mengecil masuk ke dalam Portal Exit
                int glowRadius = (int) (TILE_SIZE * (0.45 + 0.35 * Math.sin(endAnimProgress * Math.PI)));
                int centerX = px + TILE_SIZE / 2;
                int centerY = py + TILE_SIZE / 2;
                g2.setColor(new Color(90, 235, 255, 130));
                g2.fillOval(centerX - glowRadius, centerY - glowRadius, glowRadius * 2, glowRadius * 2);

                double shrink = Math.max(0.12, 1.0 - endAnimProgress * 0.88);
                int drawSize = Math.max(4, (int) Math.round(TILE_SIZE * shrink));
                int drawX = centerX - drawSize / 2;
                int drawY = centerY - drawSize / 2 - (int) Math.round(endAnimProgress * 6);
                Composite oldComp = g2.getComposite();
                float alpha = (float) Math.max(0.05, 1.0 - endAnimProgress * 0.9);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.drawImage(sprites.get(resolvePlayerKey(pPrefix, p.getDirection())), drawX, drawY, drawSize, drawSize, this);
                g2.setComposite(oldComp);
                continue;
            }

            String pKey = resolvePlayerKey(pPrefix, p.getDirection());
            g2.drawImage(sprites.get(pKey), px, py, TILE_SIZE, TILE_SIZE, this);

            if (p.isInvulnerable()) {
                String shieldKey = "shield_invulnerable_1";
                if (anim2 == 1) {
                    shieldKey = "shield_invulnerable_2";
                }
                g2.drawImage(sprites.get(shieldKey), px, py, TILE_SIZE, TILE_SIZE, this);
            }
        }

        // 8. Overlay banner singkat saat animasi WIN / LOSE berjalan
        if (endAnimState == GameState.WIN || endAnimState == GameState.LOSE) {
            drawEndBanner(g2, game);
        }
    }

    private void drawEndBanner(Graphics2D g2, Game game) {
        int w = getWidth();
        int h = getHeight();
        int fadeAlpha = (int) Math.min(140, endAnimProgress * 140);
        if (endAnimState == GameState.WIN) {
            g2.setColor(new Color(14, 34, 58, fadeAlpha));
        } else {
            g2.setColor(new Color(60, 12, 18, fadeAlpha));
        }
        g2.fillRect(0, 0, w, h);

        int barH = 54;
        int barY = (h - barH) / 2;
        g2.setColor(new Color(16, 22, 34, 215));
        g2.fillRect(0, barY, w, barH);
        if (endAnimState == GameState.WIN) {
            g2.setColor(new Color(110, 245, 160));
        } else {
            g2.setColor(new Color(235, 90, 90));
        }
        g2.fillRect(0, barY, w, 3);
        g2.fillRect(0, barY + barH - 3, w, 3);

        String msg = "MEMASUKI PORTAL EXIT...";
        if (endAnimState == GameState.LOSE) {
            if (game.getTimer() <= 0) {
                msg = "WAKTU HABIS!";
            } else {
                msg = "TERKALAHKAN!";
            }
        }
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(msg)) / 2;
        int ty = barY + (barH + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(msg, tx, ty);
    }

    private String resolveBossAttackKey(AttackPattern pattern, Position pos, Set<Position> allTiles, Position bossPos, int anim2) {
        if (pattern instanceof BubbleAttack) {
            if (anim2 == 1) {
                return "attack_bubble_2";
            }
            return "attack_bubble";
        }
        boolean hasLeft = allTiles.contains(pos.move(Direction.LEFT)) || (bossPos != null && bossPos.equals(pos.move(Direction.LEFT)));
        boolean hasRight = allTiles.contains(pos.move(Direction.RIGHT)) || (bossPos != null && bossPos.equals(pos.move(Direction.RIGHT)));
        boolean hasUp = allTiles.contains(pos.move(Direction.UP)) || (bossPos != null && bossPos.equals(pos.move(Direction.UP)));
        boolean hasDown = allTiles.contains(pos.move(Direction.DOWN)) || (bossPos != null && bossPos.equals(pos.move(Direction.DOWN)));
        boolean isHorizontal = hasLeft || hasRight;
        boolean isVertical = hasUp || hasDown;

        if (pattern instanceof AnglerSmash) {
            if (isHorizontal && !isVertical) {
                if (hasRight && !hasLeft) {
                    return "attack_angler_smash_cap_left";
                }
                if (hasLeft && !hasRight) {
                    return "attack_angler_smash_cap_right";
                }
                return "attack_angler_smash_horizontal";
            }
            if (isVertical && !isHorizontal) {
                if (hasDown && !hasUp) {
                    return "attack_angler_smash_cap_up";
                }
                if (hasUp && !hasDown) {
                    return "attack_angler_smash_cap_down";
                }
                return "attack_angler_smash_vertical";
            }
            return "attack_angler_smash_horizontal";
        }
        if (pattern instanceof Tsunami tsunami) {
            int frame = anim2 + 1;
            if (!tsunami.isHorizontalLane()) {
                if (hasDown && !hasUp) {
                    return "attack_tsunami_cap_up";
                }
                if (hasUp && !hasDown) {
                    return "attack_tsunami_cap_down";
                }
                return "attack_tsunami_vertical_" + frame;
            }
            if (hasRight && !hasLeft) {
                return "attack_tsunami_cap_left";
            }
            if (hasLeft && !hasRight) {
                return "attack_tsunami_cap_right";
            }
            return "attack_tsunami_horizontal_" + frame;
        }
        if (anim2 == 1) {
            return "attack_tail_splash_2";
        }
        return "attack_tail_splash_1";
    }

    private String resolveTileSpriteKey(Tile tile, int anim2) {
        if (tile instanceof WaterTile) {
            if (anim2 == 1) {
                return "tile_water_2";
            }
            return "tile_water";
        }
        if (tile instanceof SwitchTile) {
            return "tile_switch";
        }
        if (tile instanceof GateTile gate) {
            if (gate.isPendingClose()) {
                return "tile_gate_pending";
            }
            if (gate.getState() == GateState.OPEN) {
                return "tile_gate_open";
            }
            return "tile_gate_closed";
        }
        if (tile instanceof ExitTile exit) {
            if (exit.isActive()) {
                return "tile_exit";
            }
            return "tile_exit_locked";
        }
        return "tile_floor";
    }

    private String resolvePowerUpKey(PowerUpType type) {
        if (type == PowerUpType.BOMB_UP) {
            return "powerup_bomb_up";
        }
        if (type == PowerUpType.FIRE_UP) {
            return "powerup_fire_up";
        }
        if (type == PowerUpType.SPEED_UP) {
            return "powerup_speed_up";
        }
        if (type == PowerUpType.REMOTE_DETONATOR) {
            return "powerup_remote";
        }
        if (type == PowerUpType.KICK) {
            return "powerup_kick";
        }
        return "powerup_heart";
    }

    private String resolveBombKey(BombType type, int anim3) {
        if (type == BombType.PUMPED) {
            return "bomb_pumped_" + anim3;
        }
        if (type == BombType.REMOTE) {
            return "bomb_remote_" + anim3;
        }
        return "bomb_normal_" + anim3;
    }

    private String resolveExplosionKey(Position center, Position tile, List<Position> allTiles, int anim3) {
        if (center == null || center.equals(tile)) {
            return "explosion_center_" + anim3;
        }
        if (tile.getY() == center.getY()) {
            if (tile.getX() < center.getX() && !allTiles.contains(tile.move(Direction.LEFT))) {
                return "explosion_cap_left";
            }
            if (tile.getX() > center.getX() && !allTiles.contains(tile.move(Direction.RIGHT))) {
                return "explosion_cap_right";
            }
            return "explosion_beam_horizontal_" + anim3;
        }
        if (tile.getY() < center.getY() && !allTiles.contains(tile.move(Direction.UP))) {
            return "explosion_cap_up";
        }
        if (tile.getY() > center.getY() && !allTiles.contains(tile.move(Direction.DOWN))) {
            return "explosion_cap_down";
        }
        return "explosion_beam_vertical_" + anim3;
    }

    private String resolveEnemyKey(Enemy e, boolean bossVulnerable, int anim2) {
        if (e instanceof BossEnemy) {
            if (bossVulnerable) {
                if (anim2 == 1) {
                    return "boss_leviathan_vulnerable_2";
                }
                return "boss_leviathan_vulnerable";
            }
            if (e.getDirection() == Direction.RIGHT) {
                return "boss_leviathan_right";
            }
            return "boss_leviathan_left";
        }
        if (e instanceof ChaseEnemy ce) {
            if (ce.getState() == ChaseState.CHASE) {
                return "enemy_chase_charge";
            }
            if (e.getDirection() == Direction.RIGHT) {
                return "enemy_chase_right";
            }
            return "enemy_chase_left";
        }
        if (e.getDirection() == Direction.RIGHT) {
            return "enemy_patrol_right";
        }
        return "enemy_patrol_left";
    }

    private String resolvePlayerKey(String prefix, Direction dir) {
        if (dir == Direction.UP) {
            return prefix + "_up";
        }
        if (dir == Direction.LEFT) {
            return prefix + "_left";
        }
        if (dir == Direction.RIGHT) {
            return prefix + "_right";
        }
        return prefix + "_down";
    }
}
