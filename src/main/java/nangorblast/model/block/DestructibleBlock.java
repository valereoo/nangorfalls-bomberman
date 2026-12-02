package nangorblast.model.block;

import java.util.Objects;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.common.Position;

public class DestructibleBlock extends Block {

    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public void onHit(Bomb bomb) {
        Objects.requireNonNull(bomb, "bomb tidak boleh null");
        if (bomb.canDestroy(this)) {
            deactivate();
        }
    }
}
