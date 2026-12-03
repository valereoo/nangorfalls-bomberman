package nangorblast.model.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

class PlayerTest {

    @Test
    void testInitialState() {
        Player player = new Player(new Position(1, 1), 4.0);

        assertTrue(player.isAlive());
        assertEquals(1, player.getPosition().getX());
        assertEquals(1, player.getPosition().getY());
        assertTrue(player.getLives() >= 1);
        assertTrue(player.getBombCapacity() >= 1);
        assertTrue(player.getBlastRange() >= 1);
        assertFalse(player.isRemoteUnlocked());
    }

    @Test
    void testWaterTileSlowsPlayerByHalf() {
        double baseSpeed = 4.0;
        Player player = new Player(new Position(1, 1), baseSpeed);

        player.recalculateSpeed(1.0, false);
        double normalSpeed = player.getSpeed();

        player.recalculateSpeed(1.0, true);
        double waterSpeed = player.getSpeed();

        assertEquals(normalSpeed * 0.5, waterSpeed, 1e-6);
    }

    @Test
    void testBombCapacityTracking() {
        Player player = new Player(new Position(1, 1), 4.0);
        int capacity = player.getBombCapacity();

        for (int i = 0; i < capacity; i++) {
            assertTrue(player.canPlaceBomb());
            player.incrementActiveBombs();
        }
        assertFalse(player.canPlaceBomb());

        player.decrementActiveBombs();
        assertTrue(player.canPlaceBomb());
    }

    @Test
    void testDirectionChange() {
        Player player = new Player(new Position(2, 2), 4.0);
        player.setDirection(Direction.RIGHT);
        assertEquals(Direction.RIGHT, player.getDirection());
    }
}