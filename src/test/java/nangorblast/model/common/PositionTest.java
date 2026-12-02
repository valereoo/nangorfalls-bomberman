package nangorblast.model.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionTest {
    @Test
    void moveReturnsNeighbourInEveryDirection() {
        Position p = new Position(5, 5);
        assertEquals(new Position(5, 4), p.move(Direction.UP));
        assertEquals(new Position(5, 6), p.move(Direction.DOWN));
        assertEquals(new Position(4, 5), p.move(Direction.LEFT));
        assertEquals(new Position(6, 5), p.move(Direction.RIGHT));
    }

    @Test
    void moveDoesNotChangeOriginalPosition() {
        Position p = new Position(2, 3);
        p.move(Direction.RIGHT);
        assertEquals(new Position(2, 3), p);
    }

    @Test
    void distanceIsManhattanAndSymmetric() {
        Position a = new Position(1, 2);
        Position b = new Position(4, 6);
        assertEquals(7, a.distanceTo(b));
        assertEquals(7, b.distanceTo(a));
        assertEquals(0, a.distanceTo(a));
    }

    @Test
    void isInsideRespectsGridBounds() {
        assertTrue(new Position(0, 0).isInside(14, 10));
        assertTrue(new Position(13, 9).isInside(14, 10));
        assertFalse(new Position(14, 9).isInside(14, 10));
        assertFalse(new Position(13, 10).isInside(14, 10));
        assertFalse(new Position(-1, 0).isInside(14, 10));
    }

    @Test
    void nullArgumentsAreRejected() {
        Position p = new Position(1, 1);
        assertThrows(NullPointerException.class, () -> p.move(null));
        assertThrows(NullPointerException.class, () -> p.distanceTo(null));
    }
}
