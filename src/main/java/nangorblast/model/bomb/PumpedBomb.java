package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class PumpedBomb extends Bomb {
    public static final double FUSE_SECONDS = 4.5;
    public static final int BONUS_RANGE = 2;
    public static final int MAX_PUMPED_BLAST_RANGE = 7;
    public static final int BOSS_DAMAGE = 2;

    public PumpedBomb(Position position, Player owner) {
        this(position, owner, computePumpedRange(owner == null ? 1 : owner.getBlastRange()));
    }

    public PumpedBomb(Position position, Player owner, int rawOrComputedRange) {
        super(
                position,
                BombType.PUMPED,
                owner,
                FUSE_SECONDS,
                Math.min(MAX_PUMPED_BLAST_RANGE, Math.max(1, rawOrComputedRange)),
                BOSS_DAMAGE);
    }

    public static int computePumpedRange(int playerBaseBlastRange) {
        return Math.min(MAX_PUMPED_BLAST_RANGE, Math.max(1, playerBaseBlastRange) + BONUS_RANGE);
    }

    @Override
    public void update(double deltaSeconds) {
        super.update(deltaSeconds);
    }

    @Override
    public boolean canDestroy(Block block) {
        if (block == null) {
            return false;
        }
        if (block instanceof DestructibleBlock) {
            return true;
        }
        return "ReinforcedBlock".equals(block.getClass().getSimpleName());
    }
}