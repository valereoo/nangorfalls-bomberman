package nangorblast.model.attack;

import java.util.ArrayList;
import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class AnglerSmash extends AttackPattern {
    private double elapsedActive;

    public AnglerSmash() {
        super("AnglerSmash", 1.0, 1.0, false);
    }

    @Override
    public double getActiveDurationSeconds(int phase) {
        return 1.0;
    }

    @Override
    public boolean canUse(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        return bossPos != null && bossDir != null && grid != null;
    }

    @Override
    public void lockTarget(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        this.elapsedActive = 0.0;
    }

    @Override
    public List<Position> getAffectedTiles(
            Position bossPos,
            Direction bossDir,
            int phase,
            AttackGridQuery grid) {
        List<Position> tiles = new ArrayList<>();
        if (bossPos == null || bossDir == null || grid == null) {
            return tiles;
        }

        int range = phase >= 2 ? 4 : 3;
        int stepX = 0;
        int stepY = 0;
        switch (bossDir) {
            case UP -> stepY = -1;
            case DOWN -> stepY = 1;
            case LEFT -> stepX = -1;
            case RIGHT -> stepX = 1;
            default -> {
                return tiles;
            }
        }

        for (int step = 1; step <= range; step++) {
            Position p = new Position(bossPos.getX() + stepX * step, bossPos.getY() + stepY * step);
            if (!grid.isInsideArena(p) || grid.isBlockingAttack(p)) {
                break;
            }
            tiles.add(p);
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
    }

    @Override
    public boolean isFinished() {
        return elapsedActive >= activeDurationSeconds;
    }
}