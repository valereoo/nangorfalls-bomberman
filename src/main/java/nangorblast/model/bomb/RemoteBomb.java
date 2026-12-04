package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class RemoteBomb extends Bomb {
    public static final double REMOTE_MAX_FUSE = 9999.0;

    private boolean remoteTriggered;

    public RemoteBomb(Position position, Player owner, int blastRange) {
        super(position, owner, BombType.REMOTE, blastRange, REMOTE_MAX_FUSE);
        this.remoteTriggered = false;
    }

    public boolean isRemoteTriggered() {
        return remoteTriggered;
    }

    public void detonate() {
        if (!exploded) {
            this.remoteTriggered = true;
            triggerExplosion();
        }
    }

    @Override
    public boolean canDestroy(Block block) {
        return block instanceof DestructibleBlock;
    }

    @Override
    public void update(double dt) {
        if (exploded) {
            return;
        }
        elapsedTime += Math.max(0.0, dt);
        if (remoteTriggered) {
            triggerExplosion();
        }
    }

    @Override
    public Explosion explode() {
        detonate();
        return new Explosion(getPosition(), blastRange, owner, this);
    }

    public Explosion explode(Explosion.ExplosionGridQuery grid) {
        Explosion explosion = explode();
        if (grid != null) {
            explosion.computeSpread(grid);
        }
        return explosion;
    }
}