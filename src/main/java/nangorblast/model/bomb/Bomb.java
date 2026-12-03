package nangorblast.model.bomb;

import java.lang.reflect.Method;
import java.util.Objects;
import nangorblast.model.block.Block;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public abstract class Bomb extends GameObject {
    public static final double DEFAULT_FUSE_DURATION = 2.5;
    public static final int DEFAULT_BLAST_RANGE = 1;

    protected final Player owner;
    protected final BombType type;
    protected int blastRange;
    protected double fuseDuration;
    protected double elapsedTime;
    protected boolean exploded;

    protected Bomb(Position position) {
        this(position, null, BombType.NORMAL, DEFAULT_BLAST_RANGE, DEFAULT_FUSE_DURATION);
    }

    protected Bomb(Position position, Player owner, BombType type, int blastRange, double fuseDuration) {
        super(Objects.requireNonNull(position));
        this.owner = owner;
        this.type = (type != null) ? type : BombType.NORMAL;
        this.blastRange = Math.max(1, blastRange);
        this.fuseDuration = Math.max(0.1, fuseDuration);
        this.elapsedTime = 0.0;
        this.exploded = false;
    }

    public Player getOwner() {
        return owner;
    }

    public BombType getType() {
        return type;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public void setBlastRange(int blastRange) {
        this.blastRange = Math.max(1, blastRange);
    }

    public double getFuseDuration() {
        return fuseDuration;
    }

    public double getElapsedTime() {
        return elapsedTime;
    }

    public boolean isExploded() {
        return exploded;
    }

    public abstract boolean canDestroy(Block block);

    public void triggerExplosion() {
        if (!exploded) {
            this.exploded = true;
            onExplode();
        }
    }

    protected void onExplode() {
        if (owner == null) {
            return;
        }
        for (String methodName : new String[]{"onBombExploded", "restoreBomb", "releaseBomb"}) {
            try {
                Method m = owner.getClass().getMethod(methodName);
                m.invoke(owner);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }

    public abstract Explosion explode();

    @Override
    public void update(double dt) {
        if (exploded) {
            return;
        }
        elapsedTime += Math.max(0.0, dt);
        if (elapsedTime >= fuseDuration) {
            triggerExplosion();
        }
    }
}