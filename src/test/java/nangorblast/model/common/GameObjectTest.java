package nangorblast.model.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameObjectTest {
    private static final class Dummy extends GameObject {
        int updates;

        Dummy(Position p) {
            super(p);
        }

        @Override
        public void update(double dt) {
            updates++;
        }

        void moveTo(Position p) {
            setPosition(p);
        }
    }

    @Test
    void newObjectIsActiveAtGivenPosition() {
        Dummy d = new Dummy(new Position(3, 3));
        assertTrue(d.isActive());
        assertEquals(new Position(3, 3), d.getPosition());
    }

    @Test
    void deactivateMarksObjectInactive() {
        Dummy d = new Dummy(new Position(0, 0));
        d.deactivate();
        assertFalse(d.isActive());
    }

    @Test
    void setPositionUpdatesPosition() {
        Dummy d = new Dummy(new Position(0, 0));
        d.moveTo(new Position(1, 0));
        assertEquals(new Position(1, 0), d.getPosition());
    }

    @Test
    void nullPositionIsRejected() {
        assertThrows(NullPointerException.class, () -> new Dummy(null));
        Dummy d = new Dummy(new Position(0, 0));
        assertThrows(NullPointerException.class, () -> d.moveTo(null));
    }

    @Test
    void updateIsDelegatedToSubclass() {
        Dummy d = new Dummy(new Position(0, 0));
        d.update(0.016);
        assertEquals(1, d.updates);
    }
}
