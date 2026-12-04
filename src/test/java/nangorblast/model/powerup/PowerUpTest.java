package nangorblast.model.powerup;

import java.util.List;
import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PowerUpTest {

    static class DummyPlayer {
        int bombCapacity = 1;
        int blastRange = 1;
        int lives = 3;
        int kickQuota = 0;
        double speed = 4.0;
        boolean remoteUnlocked = false;

        public void increaseBombCapacity() {
            bombCapacity = Math.min(PowerUp.MAX_BOMB_CAPACITY, bombCapacity + 1);
        }

        public void increaseBlastRange() {
            blastRange = Math.min(PowerUp.MAX_BLAST_RANGE, blastRange + 1);
        }

        public void setSpeed(double s) {
            speed = s;
        }

        public void unlockRemote() {
            remoteUnlocked = true;
        }

        public void addLife() {
            lives = Math.min(PowerUp.MAX_LIVES, lives + 1);
        }

        public void addKickQuota(int amount) {
            kickQuota += amount;
        }
    }

    @Test
    void applyToUpdatesAllPowerUpTypesAndDeactivates() {
        DummyPlayer player = new DummyPlayer();
        double[] speedMult = new double[]{1.0};

        PowerUp bombUp = new PowerUp(new Position(1, 1), PowerUpType.BOMB_UP);
        assertTrue(bombUp.applyTo(player, speedMult, false));
        assertEquals(2, player.bombCapacity);
        assertTrue(bombUp.isCollected());
        assertFalse(bombUp.isActive());

        PowerUp fireUp = new PowerUp(new Position(1, 2), PowerUpType.FIRE_UP);
        assertTrue(fireUp.applyTo(player, speedMult, false));
        assertEquals(2, player.blastRange);

        PowerUp speedUp = new PowerUp(new Position(1, 3), PowerUpType.SPEED_UP);
        assertTrue(speedUp.applyTo(player, speedMult, false));
        assertEquals(5.0, player.speed);

        PowerUp remote = new PowerUp(new Position(1, 4), PowerUpType.REMOTE_DETONATOR);
        assertTrue(remote.applyTo(player, speedMult, false));
        assertTrue(player.remoteUnlocked);

        PowerUp heart = new PowerUp(new Position(1, 5), PowerUpType.HEART);
        assertTrue(heart.applyTo(player, speedMult, false));
        assertEquals(4, player.lives);

        PowerUp kick = new PowerUp(new Position(1, 6), PowerUpType.KICK);
        assertTrue(kick.applyTo(player, speedMult, false));
        assertEquals(PowerUp.KICK_QUOTA_PER_PICKUP, player.kickQuota);
    }

    @Test
    void factoryGuaranteesRemoteDetonatorFromCandidates() {
        PowerUpFactory factory = new PowerUpFactory();
        List<PowerUp> list = factory.assignGuaranteedRemoteDetonator(List.of(new Position(2, 2), new Position(3, 3)));
        assertEquals(1, list.size());
        assertEquals(PowerUpType.REMOTE_DETONATOR, list.get(0).getType());
    }
}
