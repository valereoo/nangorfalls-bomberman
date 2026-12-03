package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaterTileTest {

    @Test
    void isATileThatCanBeEntered() {
        WaterTile tile = new WaterTile();
        assertTrue(tile instanceof Tile);
        assertTrue(tile.isWalkable());
    }

    @Test
    void halvesThePlayerSpeed() {
        assertEquals(0.5, new WaterTile().speedModifier());
    }

    @Test
    void doesNotStopExplosions() {
        assertFalse(new WaterTile().blocksExplosion());
    }
}
