package nangorblast.engine;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.BombType;
import nangorblast.model.bomb.Explosion;
import nangorblast.model.common.Position;
import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.Enemy;
import nangorblast.model.entity.Player;
import nangorblast.model.powerup.PowerUp;
import nangorblast.model.powerup.PowerUpType;

// Menyelesaikan tabrakan antar objek tiap tick (ledakan, musuh, serangan Boss, dan ambil Power-Up)
// Bagian : Valereo
public class CollisionManager {
    private static final int MAX_CHAIN_PER_TICK = 4;

    private final Set<Player> bossAttackDamaged = new HashSet<>();
    private int lastBossAttackId = -1;

    public void reset() {
        bossAttackDamaged.clear();
        lastBossAttackId = -1;
    }

    public void resolve(Game g) {
        if (g == null || g.getCurrentMap() == null) {
            return;
        }

        List<Player> players = g.getPlayers();
        List<Enemy> enemies = g.getEnemies().activeItems();
        List<Bomb> bombs = g.getBombs().activeItems();
        List<Explosion> explosions = g.getExplosions().activeItems();
        List<PowerUp> powerUps = g.getPowerUps().activeItems();

        int chainCount = 0;

        // 1. Cek setiap ledakan aktif terhadap bom lain, musuh/boss, dan player
        for (Explosion exp : explosions) {
            if (!exp.isActive() || exp.isExpired()) {
                continue;
            }
            List<Position> area = exp.getAffectedTiles();

            // Rantai ledakan bom dibatasi per tick biar nggak nge-lag
            for (Bomb b : bombs) {
                if (chainCount >= MAX_CHAIN_PER_TICK) {
                    break;
                }
                if (b.isActive() && !b.isExploded() && area.contains(b.getPosition()) && exp.markDamagedOnce(b)) {
                    b.triggerExplosion();
                    chainCount++;
                }
            }

            // Damage ke musuh biasa & Boss Leviathan (Boss cuma mempan saat rentan)
            for (Enemy e : enemies) {
                if (!e.isAlive() || e.getPosition() == null) {
                    continue;
                }
                if (area.contains(e.getPosition()) && exp.markDamagedOnce(e)) {
                    if (e instanceof BossEnemy) {
                        if (g.isBossVulnerable()) {
                            int dmg = 1;
                            if (exp.getSourceBomb() != null && exp.getSourceBomb().getType() == BombType.PUMPED) {
                                dmg = 2;
                            }
                            e.takeDamage(dmg);
                        }
                    } else {
                        e.takeDamage(1);
                    }
                    if (!e.isAlive()) {
                        e.deactivate();
                        g.onEnemyDefeated(e);
                    }
                }
            }

            // Damage ke semua player (termasuk pemilik bom) maksimal 1x per ledakan
            for (Player p : players) {
                if (p.isAlive() && p.getPosition() != null && area.contains(p.getPosition()) && exp.markDamagedOnce(p)) {
                    g.damagePlayer(p);
                }
            }
        }

        // 2. Cek kontak langsung player dengan musuh / Boss yang masih hidup
        for (Enemy e : enemies) {
            if (!e.isAlive() || e.getPosition() == null) {
                continue;
            }
            for (Player p : players) {
                if (p.isAlive() && e.getPosition().equals(p.getPosition())) {
                    g.damagePlayer(p);
                }
            }
        }

        // 3. Cek serangan aktif Boss Leviathan terhadap player (1x damage per aktivasi serangan)
        int currentAttackId = g.getBossAttackActivationId();
        if (currentAttackId != lastBossAttackId) {
            bossAttackDamaged.clear();
            lastBossAttackId = currentAttackId;
        }
        Set<Position> bossHitTiles = g.getBossActiveAttackTiles();
        if (!bossHitTiles.isEmpty()) {
            for (Player p : players) {
                if (p.isAlive() && p.getPosition() != null && bossHitTiles.contains(p.getPosition()) && bossAttackDamaged.add(p)) {
                    g.damagePlayer(p);
                }
            }
        }

        // 4. Cek player mengambil Power-Up di map
        for (PowerUp pu : powerUps) {
            if (!pu.isActive() || pu.isCollected() || pu.getPosition() == null) {
                continue;
            }
            for (Player p : players) {
                if (p.isAlive() && pu.getPosition().equals(p.getPosition())) {
                    applyPowerUpToPlayer(pu, p);
                    break;
                }
            }
        }
    }

    private void applyPowerUpToPlayer(PowerUp pu, Player p) {
        PowerUpType type = pu.getType();
        if (type == PowerUpType.BOMB_UP) {
            p.increaseBombCapacity();
        } else if (type == PowerUpType.FIRE_UP) {
            p.increaseBlastRange();
        } else if (type == PowerUpType.SPEED_UP) {
            p.increaseSpeed(1.0);
        } else if (type == PowerUpType.REMOTE_DETONATOR) {
            p.unlockRemote();
        } else if (type == PowerUpType.HEART) {
            p.addLife();
        } else if (type == PowerUpType.KICK) {
            p.addKickQuota(Player.KICK_QUOTA_PER_PICKUP);
        }
        pu.setCollected(true);
        pu.deactivate();
    }
}
