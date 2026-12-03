package nangorblast.model.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import nangorblast.model.common.Position;
import nangorblast.model.powerup.PowerUp;
import nangorblast.model.powerup.PowerUpType;
import org.junit.jupiter.api.Test;

class DestructibleBlockPowerUpTest {

    @Test
    void hasNoHiddenPowerUpByDefault() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        assertTrue(block.getHiddenPowerUp().isEmpty());
        assertTrue(block.releasePowerUp().isEmpty());
    }

    @Test
    void keepsTheHiddenPowerUpUntilReleased() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        PowerUp powerUp = new PowerUp(new Position(3, 3), PowerUpType.REMOTE_DETONATOR);
        block.setHiddenPowerUp(powerUp);
        assertSame(powerUp, block.getHiddenPowerUp().get());
        assertTrue(block.isActive());
    }

    @Test
    void releaseGivesThePowerUpOnlyOnce() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        PowerUp powerUp = new PowerUp(new Position(3, 3), PowerUpType.HEART);
        block.setHiddenPowerUp(powerUp);
        assertSame(powerUp, block.releasePowerUp().get());
        assertTrue(block.releasePowerUp().isEmpty());
        assertTrue(block.getHiddenPowerUp().isEmpty());
    }

    @Test
    void destroyingTheBlockKeepsThePowerUpUntilReleased() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        PowerUp powerUp = new PowerUp(new Position(3, 3), PowerUpType.BOMB_UP);
        block.setHiddenPowerUp(powerUp);
        block.onHit(new StubBomb(new Position(3, 4), true));
        assertEquals(PowerUpType.BOMB_UP, block.releasePowerUp().get().getType());
    }
}
