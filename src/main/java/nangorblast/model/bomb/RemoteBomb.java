package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class RemoteBomb extends Bomb {
    public static final int BOSS_DAMAGE = 1;

    public RemoteBomb(Position position, Player owner) {
        this(position, owner, owner == null ? 1 : owner.getBlastRange());
    }

    public RemoteBomb(Position position, Player owner, int blastRange) {
        super(position, BombType.REMOTE, owner, Double.POSITIVE_INFINITY, blastRange, BOSS_DAMAGE);
    }

    @Override
    public boolean usesFuseTimer() {
        return false;
    }

    @Override
    public void update(double deltaSeconds) {
        // RemoteBomb tidak meledak otomatis berdasarkan fuse timer; dipicu manual lewat detonate() / triggerExplosion()
    }

    public Explosion detonate() {
        return triggerExplosion();
    }

    @Override
    public boolean canDestroy(Block block) {
        return block instanceof DestructibleBlock;
    }
}