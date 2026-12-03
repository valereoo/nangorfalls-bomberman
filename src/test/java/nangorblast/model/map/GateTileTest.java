package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GateTileTest {

    @Test
    void startsClosedAndBlocksEverything() {
        GateTile gate = new GateTile();
        assertTrue(gate instanceof Tile);
        assertEquals(GateState.CLOSED, gate.getState());
        assertFalse(gate.isWalkable());
        assertTrue(gate.blocksExplosion());
        assertFalse(gate.isPendingClose());
    }

    @Test
    void openGateCanBeWalkedAndLetsExplosionsPass() {
        GateTile gate = new GateTile();
        gate.open();
        assertEquals(GateState.OPEN, gate.getState());
        assertTrue(gate.isWalkable());
        assertFalse(gate.blocksExplosion());
    }

    @Test
    void closesAtOnceWhenNobodyStandsOnIt() {
        GateTile gate = new GateTile();
        gate.open();
        gate.requestClose(false);
        assertEquals(GateState.CLOSED, gate.getState());
        assertFalse(gate.isPendingClose());
    }

    @Test
    void staysOpenAndWaitsWhenSomeoneStandsOnIt() {
        GateTile gate = new GateTile();
        gate.open();
        gate.requestClose(true);
        assertEquals(GateState.OPEN, gate.getState());
        assertTrue(gate.isPendingClose());
        assertTrue(gate.isWalkable());
    }

    @Test
    void pendingCloseFinishesWhenTheTileIsEmpty() {
        GateTile gate = new GateTile();
        gate.open();
        gate.requestClose(true);
        gate.requestClose(false);
        assertEquals(GateState.CLOSED, gate.getState());
        assertFalse(gate.isPendingClose());
    }

    @Test
    void openingCancelsAPendingClose() {
        GateTile gate = new GateTile();
        gate.open();
        gate.requestClose(true);
        gate.open();
        assertEquals(GateState.OPEN, gate.getState());
        assertFalse(gate.isPendingClose());
    }
}
