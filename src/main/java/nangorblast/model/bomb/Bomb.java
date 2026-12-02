package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public abstract class Bomb extends GameObject {

    protected Bomb(Position position) {
        super(position);
    }

    public abstract boolean canDestroy(Block block);
}
