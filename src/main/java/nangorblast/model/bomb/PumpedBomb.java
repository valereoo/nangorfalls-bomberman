package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class PumpedBomb extends Bomb {
    public static final double DEFAULT_FUSE_SECONDS = 4.5;
    public static final int PUMP_RANGE_BONUS = 2;
    public static final int MAX_BLAST_RANGE = 7;
    public static final int BOSS_DAMAGE = 2;

    private int pumpCount;

    public PumpedBomb(Position position, Player owner, int baseBlastRange) {
        this(position, owner, baseBlastRange, DEFAULT_FUSE_SECONDS);
    }

    public PumpedBomb(Position position, Player owner, int baseBlastRange, double fuseDuration) {
        super(position, owner, BombType.PUMPED, Math.min(MAX_BLAST_RANGE, Math.max(1, baseBlastRange) + PUMP_RANGE_BONUS), fuseDuration);
        this.pumpCount = 0;
    }

    public int getPumpCount() {
        return pumpCount;
    }

    public int getBossDamage() {
        return BOSS_DAMAGE;
    }

    public void pump() {
        pump(PUMP_RANGE_BONUS);
    }

    public void pump(int extraRange) {
        if (exploded || extraRange <= 0 || blastRange >= MAX_BLAST_RANGE) {
            return;
        }
        int nextRange = Math.min(MAX_BLAST_RANGE, blastRange + extraRange);
        if (nextRange > blastRange) {
            blastRange = nextRange;
            pumpCount++;
        }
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