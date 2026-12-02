package nangorblast.model.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class IndestructibleBlockTest {

    @Test
    void isABlockThatStopsMovementAndExplosion() {
        IndestructibleBlock block = new IndestructibleBlock(new Position(0, 0));
        assertTrue(block instanceof Block);
        assertTrue(block.blocksMovement());
        assertTrue(block.blocksExplosion());
    }

    @Test
    void staysInPlaceAndActiveAfterUpdates() {
        IndestructibleBlock block = new IndestructibleBlock(new Position(6, 7));
        for (int i = 0; i < 100; i++) {
            block.update(0.016);
        }
        assertTrue(block.isActive());
        assertEquals(new Position(6, 7), block.getPosition());
    }

    @Test
    void survivesAnyBomb() {
        IndestructibleBlock block = new IndestructibleBlock(new Position(0, 0));
        block.onHit(new StubBomb(new Position(0, 1), true));
        assertTrue(block.isActive());
        assertTrue(block.blocksMovement());
        assertTrue(block.blocksExplosion());
    }
}
