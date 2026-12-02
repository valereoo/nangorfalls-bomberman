package nangorblast.model.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class DestructibleBlockTest {

    @Test
    void blocksMovementAndExplosionWhileIntact() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        assertTrue(block instanceof Block);
        assertTrue(block.isActive());
        assertTrue(block.blocksMovement());
        assertTrue(block.blocksExplosion());
    }

    @Test
    void isDestroyedWhenTheBombCanDestroyIt() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        block.onHit(new StubBomb(new Position(3, 4), true));
        assertFalse(block.isActive());
    }

    @Test
    void tileBecomesPassableAfterDestruction() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        block.onHit(new StubBomb(new Position(3, 4), true));
        assertFalse(block.blocksMovement());
        assertFalse(block.blocksExplosion());
    }

    @Test
    void survivesWhenTheBombCannotDestroyIt() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        block.onHit(new StubBomb(new Position(3, 4), false));
        assertTrue(block.isActive());
        assertTrue(block.blocksMovement());
    }

    @Test
    void keepsItsPosition() {
        DestructibleBlock block = new DestructibleBlock(new Position(8, 2));
        block.onHit(new StubBomb(new Position(8, 3), true));
        assertEquals(new Position(8, 2), block.getPosition());
    }

    @Test
    void nullBombIsRejected() {
        DestructibleBlock block = new DestructibleBlock(new Position(3, 3));
        assertThrows(NullPointerException.class, () -> block.onHit(null));
    }
}
