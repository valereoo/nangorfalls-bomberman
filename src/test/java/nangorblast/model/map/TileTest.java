package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TileTest {

    @Test
    void defaultTileIsWalkableAndDoesNotStopExplosion() {
        Tile tile = new Tile() {
        };
        assertTrue(tile.isWalkable());
        assertFalse(tile.blocksExplosion());
        assertEquals(1.0, tile.speedModifier());
    }

    @Test
    void floorTileUsesTheDefaults() {
        Tile tile = new FloorTile();
        assertTrue(tile instanceof Tile);
        assertTrue(tile.isWalkable());
        assertFalse(tile.blocksExplosion());
        assertEquals(1.0, tile.speedModifier());
    }
}
