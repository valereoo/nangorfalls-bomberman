package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class SwitchTileTest {

    @Test
    void triggerRunsTheToggleAction() {
        AtomicInteger calls = new AtomicInteger();
        SwitchTile tile = new SwitchTile(calls::incrementAndGet);
        assertTrue(tile instanceof Tile);
        tile.trigger();
        tile.trigger();
        assertEquals(2, calls.get());
    }

    @Test
    void isWalkableAndDoesNotStopExplosions() {
        SwitchTile tile = new SwitchTile(() -> {
        });
        assertTrue(tile.isWalkable());
        assertEquals(false, tile.blocksExplosion());
    }

    @Test
    void nullActionIsRejected() {
        assertThrows(NullPointerException.class, () -> new SwitchTile(null));
    }

    @Test
    void triggerFlipsTheGatesOfAMap() {
        GameMap map = new GameMap(14, 10);
        GateTile gate = new GateTile();
        map.setTile(new Position(5, 3), gate);
        SwitchTile tile = new SwitchTile(map::toggleGates);
        map.setTile(new Position(3, 3), tile);
        tile.trigger();
        assertEquals(GateState.OPEN, gate.getState());
        tile.trigger();
        assertEquals(GateState.CLOSED, gate.getState());
    }
}
