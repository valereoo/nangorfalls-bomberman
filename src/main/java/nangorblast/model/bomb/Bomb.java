package nangorblast.model.bomb;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.function.Predicate;
import nangorblast.model.block.Block;
import nangorblast.model.common.Direction;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public abstract class Bomb extends GameObject {
    public static final double DEFAULT_FUSE_DURATION = 2.5;
    public static final int DEFAULT_BLAST_RANGE = 1;
    public static final double DEFAULT_KICK_SPEED = 6.0;

    protected final Player owner;
    protected final BombType type;
    protected int blastRange;
    protected double fuseDuration;
    protected double elapsedTime;
    protected boolean exploded;
    protected boolean moving;
    protected Direction moveDirection;
    protected double moveAccumulator;

    protected Bomb(Position position) {
        this(position, null, BombType.NORMAL, DEFAULT_BLAST_RANGE, DEFAULT_FUSE_DURATION);
    }

    protected Bomb(Position position, Player owner, BombType type, int blastRange, double fuseDuration) {
        super(Objects.requireNonNull(position));
        this.owner = owner;
        if (type != null) {
            this.type = type;
        } else {
            this.type = BombType.NORMAL;
        }
        this.blastRange = Math.max(1, blastRange);
        this.fuseDuration = Math.max(0.1, fuseDuration);
        this.elapsedTime = 0.0;
        this.exploded = false;
        this.moving = false;
        this.moveDirection = null;
        this.moveAccumulator = 0.0;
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

    public boolean isMoving() {
        return moving;
    }

    public Direction getMoveDirection() {
        return moveDirection;
    }

    // Bonus B02: mulai meluncurkan bom ke arah dir
    public void kick(Direction dir) {
        if (exploded || dir == null) {
            return;
        }
        this.moving = true;
        this.moveDirection = dir;
        this.moveAccumulator = 0.0;
    }

    // Bonus B02: hentikan luncuran bom dan kunci posisinya
    public void stopMoving() {
        this.moving = false;
        this.moveDirection = null;
        this.moveAccumulator = 0.0;
    }

    // Bonus B02: majukan bom satu tile per langkah selama tile berikutnya bebas
    public void updateMovement(double dt, Predicate<Position> canEnter) {
        if (!moving || exploded || moveDirection == null || canEnter == null) {
            return;
        }
        moveAccumulator += Math.max(0.0, dt) * DEFAULT_KICK_SPEED;
        while (moving && moveAccumulator >= 1.0) {
            moveAccumulator -= 1.0;
            Position next = getPosition().move(moveDirection);
            if (canEnter.test(next)) {
                setPosition(next);
            } else {
                stopMoving();
            }
        }
    }

    public abstract boolean canDestroy(Block block);

    public void triggerExplosion() {
        if (!exploded) {
            this.exploded = true;
            stopMoving();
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
