package nangorblast.model.attack;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public abstract class AttackPattern {
    protected final String name;
    protected final double warningDurationSeconds;
    protected final double activeDurationSeconds;
    protected final boolean triggersVulnerabilityOnFinish;

    protected AttackPattern(
            String name,
            double warningDurationSeconds,
            double activeDurationSeconds,
            boolean triggersVulnerabilityOnFinish) {
        this.name = name;
        this.warningDurationSeconds = warningDurationSeconds;
        this.activeDurationSeconds = activeDurationSeconds;
        this.triggersVulnerabilityOnFinish = triggersVulnerabilityOnFinish;
    }

    public String getName() {
        return name;
    }

    public double getWarningDurationSeconds() {
        return warningDurationSeconds;
    }

    public abstract double getActiveDurationSeconds(int phase);

    public boolean triggersVulnerabilityOnFinish() {
        return triggersVulnerabilityOnFinish;
    }

    public abstract boolean canUse(Position bossPos, Direction bossDir, Position playerPos, AttackGridQuery grid);

    public abstract void lockTarget(
            Position bossPos,
            Direction bossDir,
            Position playerPos,
            AttackGridQuery grid);

    public abstract List<Position> getAffectedTiles(
            Position bossPos,
            Direction bossDir,
            int phase,
            AttackGridQuery grid);

    public abstract void updateAttack(
            double dt,
            int phase,
            Position bossPos,
            Direction bossDir,
            AttackGridQuery grid);

    public abstract boolean isFinished();

    public interface AttackGridQuery {
        int getWidth();
        int getHeight();
        boolean isBlockingAttack(Position pos);
        boolean isInsideArena(Position pos);
    }
}