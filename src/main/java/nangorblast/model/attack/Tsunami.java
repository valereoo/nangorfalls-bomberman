package nangorblast.model.attack;

import java.util.ArrayList;
import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class Tsunami extends AttackPattern {
    private boolean horizontalLane;
    private final List<Integer> targetLines = new ArrayList<>();
    private double elapsedActive;

    public Tsunami() {
        super("Tsunami", 1.0, 1.5, true);
    }

    @Override
    public double getActiveDurationSeconds(int phase) {
        return 1.5;
    }

    @Override
    public boolean canUse(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        return bossPos != null && playerPos != null && grid != null;
    }

    @Override
    public void lockTarget(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        this.elapsedActive = 0.0;
        this.targetLines.clear();
        if (playerPos == null || grid == null) {
            return;
        }

        // Pilih baris atau kolom yang melewati posisi player saat Warning dimulai
        this.horizontalLane = Math.abs(playerPos.getY() - bossPos.getY()) <= Math.abs(playerPos.getX() - bossPos.getX());
        int primaryLine = horizontalLane ? playerPos.getY() : playerPos.getX();
        targetLines.add(primaryLine);
    }

    public void lockTargetWithPhase(
            int phase,
            Position bossPos,
            Position playerPos,
            AttackGridQuery grid,
            boolean preferHorizontal) {
        this.elapsedActive = 0.0;
        this.targetLines.clear();
        if (playerPos == null || grid == null) {
            return;
        }

        this.horizontalLane = preferHorizontal;
        int maxLines = horizontalLane ? grid.getHeight() : grid.getWidth();
        int primary = horizontalLane ? playerPos.getY() : playerPos.getX();
        targetLines.add(primary);

        if (phase >= 2 && maxLines > 1) {
            int secondary = (primary + 1 < maxLines - 1) ? primary + 1 : primary - 1;
            if (secondary >= 1 && secondary < maxLines - 1 && secondary != primary) {
                targetLines.add(secondary);
            }
        }
    }

    public boolean isHorizontalLane() {
        return horizontalLane;
    }

    @Override
    public List<Position> getAffectedTiles(
            Position bossPos,
            Direction bossDir,
            int phase,
            AttackGridQuery grid) {
        List<Position> tiles = new ArrayList<>();
        if (grid == null || targetLines.isEmpty()) {
            return tiles;
        }

        if (horizontalLane) {
            for (int row : targetLines) {
                for (int col = 0; col < grid.getWidth(); col++) {
                    Position p = new Position(col, row);
                    if (grid.isInsideArena(p) && !grid.isBlockingAttack(p)) {
                        tiles.add(p);
                    }
                }
            }
        } else {
            for (int col : targetLines) {
                for (int row = 0; row < grid.getHeight(); row++) {
                    Position p = new Position(col, row);
                    if (grid.isInsideArena(p) && !grid.isBlockingAttack(p)) {
                        tiles.add(p);
                    }
                }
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
    }

    @Override
    public boolean isFinished() {
        return elapsedActive >= activeDurationSeconds;
    }
}