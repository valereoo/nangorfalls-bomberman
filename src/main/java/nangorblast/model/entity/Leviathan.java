package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public class Leviathan extends BossEnemy {
    public static final int LEVIATHAN_HEALTH = 10;
    public static final int LEVIATHAN_SCORE = 1000;
    public static final double LEVIATHAN_SPEED = 1.75;
    public static final double DEFAULT_ATTACK_COOLDOWN = 3.0;

    public Leviathan(Position spawnPos) {
        super(
                spawnPos,
                Direction.LEFT,
                LEVIATHAN_HEALTH,
                LEVIATHAN_SPEED,
                LEVIATHAN_SCORE,
                DEFAULT_ATTACK_COOLDOWN
        );
    }

    @Override
    public void update(double dt, GameMap map, List<Player> players) {
        if (!isAlive()) {
            return;
        }

        double safeDt = Math.max(0.0, dt);
        if (speed > 0.0) {
            moveTimer += safeDt;
            double stepInterval = 1.0 / speed;
            if (moveTimer >= stepInterval) {
                moveTimer -= stepInterval;
                stepTowardNearestPlayer(map, players);
            }
        }

        if (tickAttackCooldown(safeDt)) {
            performAttack(map, players);
        }
    }

    @Override
    protected void performAttack(GameMap map, List<Player> players) {
        // Hook serangan bos (misalnya pola gelombang/proyektil ditangani controller/engine)
    }

    private void stepTowardNearestPlayer(GameMap map, List<Player> players) {
        if (position == null || map == null) {
            return;
        }
        Position target = null;
        int bestDist = Integer.MAX_VALUE;

        if (players != null) {
            for (Player p : players) {
                if (p == null || !p.isAlive() || p.getPosition() == null) {
                    continue;
                }
                int dist = Math.abs(p.getPosition().getX() - position.getX())
                        + Math.abs(p.getPosition().getY() - position.getY());
                if (dist < bestDist) {
                    bestDist = dist;
                    target = p.getPosition();
                }
            }
        }

        if (target != null) {
            int dx = target.getX() - position.getX();
            int dy = target.getY() - position.getY();
            if (Math.abs(dx) >= Math.abs(dy)) {
                if (dx != 0 && tryStep(dx > 0 ? Direction.RIGHT : Direction.LEFT, map)) {
                    return;
                }
                if (dy != 0 && tryStep(dy > 0 ? Direction.DOWN : Direction.UP, map)) {
                    return;
                }
            } else {
                if (dy != 0 && tryStep(dy > 0 ? Direction.DOWN : Direction.UP, map)) {
                    return;
                }
                if (dx != 0 && tryStep(dx > 0 ? Direction.RIGHT : Direction.LEFT, map)) {
                    return;
                }
            }
        }

        for (Direction d : Direction.values()) {
            if (tryStep(d, map)) {
                return;
            }
        }
    }

    private boolean tryStep(Direction dir, GameMap map) {
        if (dir == null || position == null) {
            return false;
        }
        Position next = position.move(dir);
        if (next == null || next.getX() < 0 || next.getY() < 0) {
            return false;
        }
        this.position = next;
        this.direction = dir;
        return true;
    }
}