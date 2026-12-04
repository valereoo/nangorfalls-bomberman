package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public abstract class Bomb extends GameObject {
    private final BombType type;
    private final Player owner;
    private final double fuseDuration;
    private final int blastRange;
    private final int bossDamage;

    private double elapsedSeconds = 0.0;
    private boolean exploded = false;

    protected Bomb(Position position) {
        this(position, BombType.NORMAL, null, 3.0, 1, 1);
    }

    protected Bomb(
            Position position,
            BombType type,
            Player owner,
            double fuseDuration,
            int blastRange,
            int bossDamage) {
        super(position);
        this.type = type == null ? BombType.NORMAL : type;
        this.owner = owner;
        this.fuseDuration = fuseDuration;
        this.blastRange = Math.max(1, blastRange);
        this.bossDamage = Math.max(0, bossDamage);
    }

    public BombType getType() {
        return type;
    }

    public Player getOwner() {
        return owner;
    }

    public double getFuseDuration() {
        return fuseDuration;
    }

    public double getElapsedSeconds() {
        return elapsedSeconds;
    }

    public double getRemainingSeconds() {
        if (!usesFuseTimer() || Double.isInfinite(fuseDuration)) {
            return Double.POSITIVE_INFINITY;
        }
        return Math.max(0.0, fuseDuration - elapsedSeconds);
    }

    public int getBlastRange() {
        return blastRange;
    }

    public int getBossDamage() {
        return bossDamage;
    }

    public boolean isExploded() {
        return exploded;
    }

    public boolean isActive() {
        return !exploded;
    }

    public boolean usesFuseTimer() {
        return true;
    }

    @Override
    public void update(double deltaSeconds) {
        if (exploded || !usesFuseTimer() || Double.isInfinite(fuseDuration)) {
            return;
        }
        if (deltaSeconds > 0) {
            elapsedSeconds += deltaSeconds;
        }
        if (elapsedSeconds >= fuseDuration) {
            triggerExplosion();
        }
    }

   public Explosion triggerExplosion() {
        if (!exploded) {
            exploded = true;
        }
        return new Explosion(getPosition(), blastRange, owner, this);
    }

    public abstract boolean canDestroy(Block block);
}