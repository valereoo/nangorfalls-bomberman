package nangorblast.model.attack;

import java.util.ArrayList;
import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class TailSplash extends AttackPattern {
    private double elapsedActive;

    public TailSplash() {
        super("TailSplash", 1.0, 1.0, true);
    }

    @Override
    public double getActiveDurationSeconds(int phase) {
        return phase >= 2 ? 0.5 : 1.0;
    }

    @Override
    public boolean canUse(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid) {
        return bossPos != null && grid != null;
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
        if (bossPos == null || grid == null) {
            return tiles;
        }

        int[] dx = {-1, 0, 1, -1, 1, -1, 0, 1};
        int[] dy = {-1, -1, -1, 0, 0, 1, 1, 1};

        for (int i = 0; i < 8; i++) {
            Position p = new Position(bossPos.getX() + dx[i], bossPos.getY() + dy[i]);
            if (grid.isInsideArena(p) && !grid.isBlockingAttack(p)) {
                tiles.add(p);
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

    public boolean isFinished(int phase) {
        return elapsedActive >= getActiveDurationSeconds(phase);
    }
}