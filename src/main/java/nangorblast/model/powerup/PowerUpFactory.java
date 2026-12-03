package nangorblast.model.powerup;

import nangorblast.model.common.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PowerUpFactory {
    public static final double DROP_CHANCE = 0.30;

    private final Random random;
    private boolean guaranteedRemoteSpawned;

    public PowerUpFactory() {
        this(new Random());
    }

    public PowerUpFactory(Random random) {
        this.random = random != null ? random : new Random();
        this.guaranteedRemoteSpawned = false;
    }

    public void resetGuaranteedTracker() {
        this.guaranteedRemoteSpawned = false;
    }

    public PowerUp createPowerUp(Position position, PowerUpType type) {
    return new PowerUp(new Position(position.getX(), position.getY()), type);
    }

    public PowerUpType randomType() {
        PowerUpType[] values = PowerUpType.values();
        return values[random.nextInt(values.length)];
    }

    /**
     * Dipanggil saat DestructibleBlock dihancurkan.
     * @param position posisi tile yang dapat dilalui
     * @param remainingDestructibleBlocks jumlah DestructibleBlock tersisa setelah block ini hancur
     */
    public PowerUp tryCreateFromDestructibleBlock(Position position, int remainingDestructibleBlocks) {
        boolean shouldDrop = random.nextDouble() < DROP_CHANCE;

        // Jika Remote Detonator belum pernah muncul dan ini blok destructible terakhir, paksa munculkan
        if (!guaranteedRemoteSpawned && remainingDestructibleBlocks <= 0) {
            guaranteedRemoteSpawned = true;
            return createPowerUp(position, PowerUpType.REMOTE_DETONATOR);
        }

        if (!shouldDrop) {
            return null;
        }

        PowerUpType chosenType = !guaranteedRemoteSpawned && random.nextDouble() < 0.25
                ? PowerUpType.REMOTE_DETONATOR
                : randomType();

        if (chosenType == PowerUpType.REMOTE_DETONATOR) {
            guaranteedRemoteSpawned = true;
        }

        return createPowerUp(position, chosenType);
    }

    /**
     * Menjamin minimal satu Remote Detonator tersedia di salah satu posisi DestructibleBlock pada map.
     */
    public List<PowerUp> assignGuaranteedRemoteDetonator(List<Position> candidatePositions) {
        if (candidatePositions == null || candidatePositions.isEmpty()) {
            return Collections.emptyList();
        }
        List<Position> copy = new ArrayList<>(candidatePositions);
        Position chosen = copy.get(random.nextInt(copy.size()));
        guaranteedRemoteSpawned = true;
        return List.of(createPowerUp(chosen, PowerUpType.REMOTE_DETONATOR));
    }

    public boolean isGuaranteedRemoteSpawned() {
        return guaranteedRemoteSpawned;
    }
}