package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExitTileTest {

    @Test
    void startsInactive() {
        ExitTile exit = new ExitTile();
        assertTrue(exit instanceof Tile);
        assertFalse(exit.isActive());
    }

    @Test
    void canBeActivatedAndDeactivated() {
        ExitTile exit = new ExitTile();
        exit.setActive(true);
        assertTrue(exit.isActive());
        exit.setActive(false);
        assertFalse(exit.isActive());
    }

    @Test
    void canAlwaysBeWalkedOnAndDoesNotStopExplosions() {
        ExitTile exit = new ExitTile();
        assertTrue(exit.isWalkable());
        assertFalse(exit.blocksExplosion());
    }
}
