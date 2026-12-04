package nangorblast.model.block;

import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.Explosion;
import nangorblast.model.common.Position;

final class StubBomb extends Bomb {

    private final boolean destroys;

    StubBomb(Position position, boolean destroys) {
        super(position);
        this.destroys = destroys;
    }

    @Override
    public boolean canDestroy(Block block) {
        return destroys;
    }

    @Override
    public Explosion explode() {
        return null;
    }

    @Override
    public void update(double dt) {
    }
}
