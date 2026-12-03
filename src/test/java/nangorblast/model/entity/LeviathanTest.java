package nangorblast.model.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import nangorblast.model.common.Position;

class LeviathanTest {

    @Test
    void testLeviathanInitialState() {
        Position startPos = new Position(5, 5);
        Leviathan leviathan = new Leviathan(startPos, 2.0);

        assertNotNull(leviathan);
        assertEquals(startPos, leviathan.getPosition());
        assertTrue(leviathan.isAlive());
    }
}