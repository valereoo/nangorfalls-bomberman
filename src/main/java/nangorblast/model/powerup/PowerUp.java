package nangorblast.model.powerup;

import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public class PowerUp extends GameObject {
    private final PowerUpType type;

    public PowerUp(Position position, PowerUpType type) {
        super(position);
        this.type = type;
    }

    public PowerUpType getType() {
        return type;
    }

    @Override
    public void update(double dt) {
        // Tidak ada logika update per-frame untuk item power-up statis
    }
}