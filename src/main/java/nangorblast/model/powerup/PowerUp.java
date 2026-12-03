package nangorblast.model.powerup;

import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class PowerUp extends GameObject {
    private final PowerUpType type;
    private boolean collected;

    public PowerUp(Position position, PowerUpType type) {
        super(position == null ? null : new Position(position.getX(), position.getY()));
        this.type = type;
        this.collected = false;
    }

    public PowerUpType getType() {
        return type;
    }

    public boolean isCollected() {
        return collected;
    }

    public void applyTo(Player player, double[] speedMultiplierRef, boolean onWaterTile) {
        if (player == null || !player.isAlive() || collected || type == null) {
            return;
        }

        switch (type) {
            case BOMB_UP -> player.increaseBombCapacity();
            case FIRE_UP -> player.increaseBlastRange();
            case SPEED_UP -> {
                if (speedMultiplierRef != null && speedMultiplierRef.length > 0) {
                    speedMultiplierRef[0] = Math.min(2.0, speedMultiplierRef[0] + 0.5);
                    player.recalculateSpeed(speedMultiplierRef[0], onWaterTile);
                }
            }
            case REMOTE_DETONATOR -> player.unlockRemote();
            case HEART -> player.increaseLife();
        }

        this.collected = true;
    }

    @Override
    public void update(double dt) {
        // PowerUp bersifat statis di tile hingga diambil Player
    }
}