package nangorblast.model.block;

import java.util.Objects;
import java.util.Optional;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.common.Position;
import nangorblast.model.powerup.PowerUp;

public class DestructibleBlock extends Block {

    private volatile PowerUp hiddenPowerUp;

    public DestructibleBlock(Position position) {
        super(position);
    }

    public void setHiddenPowerUp(PowerUp powerUp) {
        this.hiddenPowerUp = powerUp;
    }

    public Optional<PowerUp> getHiddenPowerUp() {
        return Optional.ofNullable(hiddenPowerUp);
    }

    public synchronized Optional<PowerUp> releasePowerUp() {
        PowerUp released = hiddenPowerUp;
        hiddenPowerUp = null;
        return Optional.ofNullable(released);
    }

    @Override
    public void onHit(Bomb bomb) {
        Objects.requireNonNull(bomb, "bomb tidak boleh null");
        if (bomb.canDestroy(this)) {
            deactivate();
        }
    }
}
