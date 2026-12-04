package nangorblast.model.attack;

import java.util.ArrayList;
import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class BubbleAttack extends AttackPattern {
    private final List<Projectile> activeProjectiles = new ArrayList<>();
    private final List<Position> lockedTargets = new ArrayList<>();
    private double elapsedActive;

    public BubbleAttack() {
        super("BubbleAttack", 1.0, 0.75, false);
    }

    @Override
    public double getActiveDurationSeconds(int phase) {
        return 0.75;
    }

    @Override
    public boolean canUse(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        return bossPos != null && playerPos != null && grid != null;
    }

    @Override
    public void lockTarget(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        this.elapsedActive = 0.0;
        this.activeProjectiles.clear();
        this.lockedTargets.clear();
        if (playerPos != null) {
            this.lockedTargets.add(new Position(playerPos.getX(), playerPos.getY()));
        }
    }

    public void lockTargetsForPhase(
            int phase,
            Position bossPos,
            Position playerPos,
            List<Position> secondaryTargets) {
        this.elapsedActive = 0.0;
        this.activeProjectiles.clear();
        this.lockedTargets.clear();

        if (playerPos != null) {
            this.lockedTargets.add(new Position(playerPos.getX(), playerPos.getY()));
        }
        if (phase >= 2 && secondaryTargets != null) {
            for (Position candidate : secondaryTargets) {
                if (candidate == null) {
                    continue;
                }
                boolean sameAsPrimary = !lockedTargets.isEmpty()
                        && lockedTargets.get(0).getX() == candidate.getX()
                        && lockedTargets.get(0).getY() == candidate.getY();
                if (!sameAsPrimary) {
                    this.lockedTargets.add(new Position(candidate.getX(), candidate.getY()));
                    break;
                }
            }
        }

        if (bossPos != null) {
            for (Position target : lockedTargets) {
                Direction dir = resolveCardinalDirection(bossPos, target);
                if (dir != null) {
                    activeProjectiles.add(new Projectile(bossPos, dir, target, 8.0));
                }
            }
        }
    }

    private Direction resolveCardinalDirection(Position from, Position to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        if (dx == 0 && dy == 0) {
            return null;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx > 0 ? Direction.RIGHT : Direction.LEFT;
        }
        return dy > 0 ? Direction.DOWN : Direction.UP;
    }

    @Override
    public List<Position> getAffectedTiles(
            Position bossPos,
            Direction bossDir,
            int phase,
            AttackGridQuery grid) {
        List<Position> tiles = new ArrayList<>();
        if (activeProjectiles.isEmpty()) {
            for (Position target : lockedTargets) {
                tiles.add(new Position(target.getX(), target.getY()));
            }
            return tiles;
        }
        for (Projectile p : activeProjectiles) {
            if (p.getPosition() != null) {
                tiles.add(new Position(p.getPosition().getX(), p.getPosition().getY()));
            }
        }
        return tiles;
    }

    @Override
    public void updateAttack(
            double dt,
            int phase,
            Position bossPos,
            Direction bossDir,
            AttackGridQuery grid) {
        elapsedActive += dt;
        for (Projectile p : activeProjectiles) {
            if (!p.isFinished()) {
                p.stepWithGrid(dt, grid);
            }
        }
    }

    @Override
    public boolean isFinished() {
        return elapsedActive >= activeDurationSeconds;
    }

    public List<Projectile> getActiveProjectiles() {
        return activeProjectiles;
    }
}