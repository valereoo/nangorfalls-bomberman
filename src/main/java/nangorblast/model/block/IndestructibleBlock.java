package nangorblast.model.block;

import nangorblast.model.bomb.Bomb;
import nangorblast.model.common.Position;

public class IndestructibleBlock extends Block {

    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public void onHit(Bomb bomb) {
    }
}
