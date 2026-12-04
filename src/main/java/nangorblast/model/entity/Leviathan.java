package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public class Leviathan extends BossEnemy {
    public static final int LEVIATHAN_HEALTH = 8;
    public static final int LEVIATHAN_SCORE = 500;
    public static final double LEVIATHAN_SPEED = 0.0;
    public static final double DEFAULT_ATTACK_COOLDOWN = 5.0;

    public Leviathan(Position spawnPos) {
        super(spawnPos, Direction.LEFT, LEVIATHAN_HEALTH, LEVIATHAN_SPEED, LEVIATHAN_SCORE, DEFAULT_ATTACK_COOLDOWN);
    }

    @Override
    public void update(double dt, GameMap map, List<Player> players) {
        if (!isAlive()) {
            return;
        }
        double safeDt = Math.max(0.0, dt);
        faceNearestPlayer(players);

        if (tickAttackCooldown(safeDt)) {
            performAttack(map, players);
        }
    }

    @Override
    protected void performAttack(GameMap map, List<Player> players) {
        // Hook serangan bos (pola serangan 4 AttackPattern ditangani oleh engine)
    }

    // Hadapkan arah boss ke player terdekat tanpa menembus tembok/block/gate
    private void faceNearestPlayer(List<Player> players) {
        if (position == null || players == null) {
            return;
        }
        Position target = null;
        int bestDist = Integer.MAX_VALUE;
        for (Player p : players) {
            if (p == null || !p.isAlive() || p.getPosition() == null) {
                continue;
            }
            int dist = Math.abs(p.getPosition().getX() - position.getX()) + Math.abs(p.getPosition().getY() - position.getY());
            if (dist < bestDist) {
                bestDist = dist;
                target = p.getPosition();
            }
        }
        if (target == null) {
            return;
        }
        int dx = target.getX() - position.getX();
        int dy = target.getY() - position.getY();
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (dx > 0) {
                this.direction = Direction.RIGHT;
            } else if (dx < 0) {
                this.direction = Direction.LEFT;
            }
        } else {
            if (dy > 0) {
                this.direction = Direction.DOWN;
            } else if (dy < 0) {
                this.direction = Direction.UP;
            }
        }
    }
}
