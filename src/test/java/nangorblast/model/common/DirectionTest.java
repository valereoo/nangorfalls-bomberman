package nangorblast.model.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class DirectionTest {
    @Test
    void oppositeIsInvolution() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.opposite().opposite());
            assertNotEquals(d, d.opposite());
        }
    }

    @Test
    void oppositeCancelsOutMovement() {
        Position start = new Position(7, 4);
        for (Direction d : Direction.values()) {
            assertEquals(start, start.move(d).move(d.opposite()));
        }
    }
}
