package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class NormalBomb extends Bomb {
    public static final double DEFAULT_FUSE_SECONDS = 3.0;

    public NormalBomb(Position position, Player owner, int blastRange) {
        this(position, owner, blastRange, DEFAULT_FUSE_SECONDS);
    }

    public NormalBomb(Position position, Player owner, int blastRange, double fuseDuration) {
        super(position, owner, BombType.NORMAL, blastRange, fuseDuration);
    }

    @Override
    public boolean canDestroy(Block block) {
        return block instanceof DestructibleBlock;
    }

    @Override
    public Explosion explode() {
        triggerExplosion();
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