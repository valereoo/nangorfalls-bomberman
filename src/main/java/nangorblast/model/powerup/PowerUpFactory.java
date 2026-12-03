package nangorblast.model.powerup;

import java.util.List;
import java.util.Random;
import nangorblast.model.common.Position;

public class PowerUpFactory {
    public static final double SPAWN_CHANCE = 0.30;

    private final Random random;

    public PowerUpFactory() {
        this(new Random());
    }

    public PowerUpFactory(Random random) {
        this.random = (random != null) ? random : new Random();
    }

    public PowerUp createRandomPowerUp(Position position) {
        if (position == null) {
            return null;
        }
        if (random.nextDouble() >= SPAWN_CHANCE) {
            return null;
        }
        PowerUpType[] types = PowerUpType.values();
        if (types.length == 0) {
            return null;
        }
        PowerUpType chosen = types[random.nextInt(types.length)];
        return new PowerUp(position, chosen);
    }

    public PowerUp createPowerUp(Position position, PowerUpType type) {
        if (position == null || type == null) {
            return null;
        }
        return new PowerUp(position, type);
    }

    public List<PowerUp> assignGuaranteedRemoteDetonator(List<Position> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }
        Position chosen = candidates.get(random.nextInt(candidates.size()));
        if (chosen == null) {
            return List.of();
        }
        return List.of(new PowerUp(chosen, PowerUpType.REMOTE_DETONATOR));
    }
}