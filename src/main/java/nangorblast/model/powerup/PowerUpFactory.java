package nangorblast.model.powerup;

import java.util.Random;
import nangorblast.model.common.Position;

public class PowerUpFactory {
    public static final double DROP_CHANCE = 0.30;

    private final Random random;
    private boolean remoteDetonatorGuaranteedDropped;

    public PowerUpFactory() {
        this(new Random());
    }

    public PowerUpFactory(Random random) {
        this.random = random == null ? new Random() : random;
        this.remoteDetonatorGuaranteedDropped = false;
    }

    public void resetMapGuarantee() {
        this.remoteDetonatorGuaranteedDropped = false;
    }

    public PowerUp createFromDestroyedBlock(Position position, boolean forceDrop) {
        if (position == null) {
            return null;
        }

        if (!forceDrop && random.nextDouble() >= DROP_CHANCE) {
            return null;
        }

        PowerUpType chosenType = pickRandomType();
        if (chosenType == PowerUpType.REMOTE_DETONATOR) {
            remoteDetonatorGuaranteedDropped = true;
        }
        return new PowerUp(new Position(position.getX(), position.getY()), chosenType);
    }

    public PowerUp createGuaranteedRemoteDetonator(Position position) {
        if (position == null) {
            return null;
        }
        remoteDetonatorGuaranteedDropped = true;
        return new PowerUp(new Position(position.getX(), position.getY()), PowerUpType.REMOTE_DETONATOR);
    }

    public boolean isRemoteDetonatorGuaranteedDropped() {
        return remoteDetonatorGuaranteedDropped;
    }

    private PowerUpType pickRandomType() {
        PowerUpType[] values = PowerUpType.values();
        return values[random.nextInt(values.length)];
    }
}