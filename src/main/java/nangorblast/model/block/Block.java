package nangorblast.model.block;

import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public abstract class Block extends GameObject {

    protected Block(Position position) {
        super(position);
    }

    public boolean blocksMovement() {
        return isActive();
    }

    public boolean blocksExplosion() {
        return isActive();
    }

    @Override
    public void update(double dt) {
    }
}
