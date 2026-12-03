package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class GateControllerTest {

    private static final Position A = new Position(5, 3);
    private static final Position B = new Position(4, 6);

    private static GateController withTwoGates(GateTile a, GateTile b) {
        GateController controller = new GateController();
        controller.register(A, a);
        controller.register(B, b);
        return controller;
    }

    @Test
    void registersGates() {
        GateController controller = withTwoGates(new GateTile(), new GateTile());
        assertEquals(2, controller.size());
    }

    @Test
    void toggleOpensAllClosedGates() {
        GateTile a = new GateTile();
        GateTile b = new GateTile();
        withTwoGates(a, b).toggle(p -> false);
        assertEquals(GateState.OPEN, a.getState());
        assertEquals(GateState.OPEN, b.getState());
    }

    @Test
    void toggleTwiceClosesThemAgain() {
        GateTile a = new GateTile();
        GateTile b = new GateTile();
        GateController controller = withTwoGates(a, b);
        controller.toggle(p -> false);
        controller.toggle(p -> false);
        assertEquals(GateState.CLOSED, a.getState());
        assertEquals(GateState.CLOSED, b.getState());
    }

    @Test
    void occupiedGateWaitsToCloseWhileTheOtherClosesAtOnce() {
        GateTile a = new GateTile();
        GateTile b = new GateTile();
        GateController controller = withTwoGates(a, b);
        controller.toggle(p -> false);
        controller.toggle(p -> p.equals(A));
        assertEquals(GateState.OPEN, a.getState());
        assertTrue(a.isPendingClose());
        assertEquals(GateState.CLOSED, b.getState());
    }

    @Test
    void updateKeepsWaitingWhileTheTileIsStillOccupied() {
        GateTile a = new GateTile();
        GateController controller = withTwoGates(a, new GateTile());
        controller.toggle(p -> false);
        controller.toggle(p -> p.equals(A));
        controller.update(p -> p.equals(A));
        assertEquals(GateState.OPEN, a.getState());
        assertTrue(a.isPendingClose());
    }

    @Test
    void updateClosesThePendingGateOnceTheTileIsEmpty() {
        GateTile a = new GateTile();
        GateController controller = withTwoGates(a, new GateTile());
        controller.toggle(p -> false);
        controller.toggle(p -> p.equals(A));
        controller.update(p -> false);
        assertEquals(GateState.CLOSED, a.getState());
        assertFalse(a.isPendingClose());
    }

    @Test
    void updateDoesNotTouchGatesWithoutPendingClose() {
        GateTile a = new GateTile();
        GateController controller = withTwoGates(a, new GateTile());
        controller.toggle(p -> false);
        controller.update(p -> false);
        assertEquals(GateState.OPEN, a.getState());
    }

    @Test
    void nullArgumentsAreRejected() {
        GateController controller = new GateController();
        assertThrows(NullPointerException.class, () -> controller.register(null, new GateTile()));
        assertThrows(NullPointerException.class, () -> controller.register(A, null));
        assertThrows(NullPointerException.class, () -> controller.toggle(null));
        assertThrows(NullPointerException.class, () -> controller.update(null));
    }
}
