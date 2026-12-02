package nangorblast.model.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import nangorblast.model.bomb.Bomb;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class BlockTest {

    private static Block newBlock(Position position) {
        return new Block(position) {
            @Override
            public void onHit(Bomb bomb) {
            }
        };
    }

    @Test
    void activeBlockStopsMovementAndExplosion() {
        Block block = newBlock(new Position(2, 3));
        assertTrue(block.isActive());
        assertTrue(block.blocksMovement());
        assertTrue(block.blocksExplosion());
    }

    @Test
    void deactivatedBlockNoLongerBlocksAnything() {
        Block block = newBlock(new Position(2, 3));
        block.deactivate();
        assertFalse(block.isActive());
        assertFalse(block.blocksMovement());
        assertFalse(block.blocksExplosion());
    }

    @Test
    void blockKeepsItsPositionAndIsAGameObject() {
        Block block = newBlock(new Position(4, 5));
        assertEquals(new Position(4, 5), block.getPosition());
        assertTrue(block instanceof GameObject);
    }

    @Test
    void updateDoesNotChangeAStaticBlock() {
        Block block = newBlock(new Position(1, 1));
        block.update(1.0);
        assertTrue(block.isActive());
        assertEquals(new Position(1, 1), block.getPosition());
    }

    @Test
    void nullPositionIsRejected() {
        assertThrows(NullPointerException.class, () -> newBlock(null));
    }
}
