package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class NormalBomb extends Bomb {
    public static final double FUSE_SECONDS = 3.0;
    public static final int BOSS_DAMAGE = 1;

    public NormalBomb(Position position, Player owner) {
        this(position, owner, owner == null ? 1 : owner.getBlastRange());
    }

    public NormalBomb(Position position, Player owner, int blastRange) {
        super(position, BombType.NORMAL, owner, FUSE_SECONDS, blastRange, BOSS_DAMAGE);
    }

    @Override
    public void update(double deltaSeconds) {
        super.update(deltaSeconds);
    }

    @Override
    public boolean canDestroy(Block block) {
        return block instanceof DestructibleBlock;
    }
}