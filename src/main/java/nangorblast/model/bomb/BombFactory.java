package nangorblast.model.bomb;

import java.lang.reflect.Method;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class BombFactory {
    public Bomb createBomb(BombType type, Position position, Player owner) {
        int range = resolvePlayerBlastRange(owner);
        return createBomb(type, position, owner, range);
    }

    public Bomb createBomb(BombType type, Position position, Player owner, int blastRange) {
        BombType resolvedType = (type != null) ? type : BombType.NORMAL;
        return switch (resolvedType) {
            case PUMPED -> new PumpedBomb(position, owner, blastRange);
            case REMOTE -> new RemoteBomb(position, owner, blastRange);
            case NORMAL -> new NormalBomb(position, owner, blastRange);
        };
    }

    public NormalBomb createNormalBomb(Position position, Player owner, int blastRange) {
        return new NormalBomb(position, owner, blastRange);
    }

    public PumpedBomb createPumpedBomb(Position position, Player owner, int blastRange) {
        return new PumpedBomb(position, owner, blastRange);
    }

    public RemoteBomb createRemoteBomb(Position position, Player owner, int blastRange) {
        return new RemoteBomb(position, owner, blastRange);
    }

    private static int resolvePlayerBlastRange(Player owner) {
        if (owner == null) {
            return Bomb.DEFAULT_BLAST_RANGE;
        }
        for (String name : new String[]{"getBlastRange", "getBombRange", "getRange"}) {
            try {
                Method m = owner.getClass().getMethod(name);
                Object res = m.invoke(owner);
                if (res instanceof Number n) {
                    return Math.max(1, n.intValue());
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return Bomb.DEFAULT_BLAST_RANGE;
    }
}