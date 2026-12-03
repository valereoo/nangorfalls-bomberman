package nangorblast.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import nangorblast.engine.GameMode;
import nangorblast.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

// Unit test buat pastiin terjemahan keymap P1 & P2 Co-op di InputHandler berjalan bener
// Bagian : Valereo
class InputHandlerTest {

    private static final Component DUMMY_SOURCE = new Component() {};

    private static KeyEvent keyPress(int keyCode) {
        return keyPress(keyCode, KeyEvent.KEY_LOCATION_STANDARD);
    }

    private static KeyEvent keyPress(int keyCode, int location) {
        return new KeyEvent(
                DUMMY_SOURCE,
                KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(),
                0,
                keyCode,
                KeyEvent.CHAR_UNDEFINED,
                location
        );
    }

    @Test
    void translatesPlayer1MovementAndActions() throws InvalidInputException {
        InputHandler handler = new InputHandler(GameMode.SINGLE);

        assertEquals(new PlayerCommand(1, InputCommand.MOVE_UP), handler.translate(keyPress(KeyEvent.VK_W)));
        assertEquals(new PlayerCommand(1, InputCommand.MOVE_DOWN), handler.translate(keyPress(KeyEvent.VK_S)));
        assertEquals(new PlayerCommand(1, InputCommand.MOVE_LEFT), handler.translate(keyPress(KeyEvent.VK_A)));
        assertEquals(new PlayerCommand(1, InputCommand.MOVE_RIGHT), handler.translate(keyPress(KeyEvent.VK_D)));
        assertEquals(new PlayerCommand(1, InputCommand.PLACE_BOMB), handler.translate(keyPress(KeyEvent.VK_B)));
        assertEquals(new PlayerCommand(1, InputCommand.PLACE_BOMB), handler.translate(keyPress(KeyEvent.VK_SPACE)));
        assertEquals(new PlayerCommand(1, InputCommand.SELECT_NORMAL), handler.translate(keyPress(KeyEvent.VK_1)));
        assertEquals(new PlayerCommand(1, InputCommand.SELECT_PUMPED), handler.translate(keyPress(KeyEvent.VK_E)));
        assertEquals(new PlayerCommand(1, InputCommand.SELECT_REMOTE), handler.translate(keyPress(KeyEvent.VK_R)));
        assertEquals(new PlayerCommand(1, InputCommand.DETONATE), handler.translate(keyPress(KeyEvent.VK_Q)));
        assertEquals(new PlayerCommand(1, InputCommand.KICK_BOMB), handler.translate(keyPress(KeyEvent.VK_K)));
        assertEquals(new PlayerCommand(1, InputCommand.PAUSE), handler.translate(keyPress(KeyEvent.VK_P)));
        assertEquals(new PlayerCommand(1, InputCommand.PAUSE), handler.translate(keyPress(KeyEvent.VK_ESCAPE)));
    }

    @Test
    void translatesPlayer2CoopKeysIncludingRightShiftDetonate() throws InvalidInputException {
        InputHandler handler = new InputHandler(GameMode.COOP);

        assertEquals(new PlayerCommand(2, InputCommand.MOVE_UP), handler.translate(keyPress(KeyEvent.VK_UP)));
        assertEquals(new PlayerCommand(2, InputCommand.MOVE_DOWN), handler.translate(keyPress(KeyEvent.VK_DOWN)));
        assertEquals(new PlayerCommand(2, InputCommand.MOVE_LEFT), handler.translate(keyPress(KeyEvent.VK_LEFT)));
        assertEquals(new PlayerCommand(2, InputCommand.MOVE_RIGHT), handler.translate(keyPress(KeyEvent.VK_RIGHT)));
        assertEquals(new PlayerCommand(2, InputCommand.PLACE_BOMB), handler.translate(keyPress(KeyEvent.VK_ENTER)));
        assertEquals(new PlayerCommand(2, InputCommand.SELECT_NORMAL), handler.translate(keyPress(KeyEvent.VK_OPEN_BRACKET)));
        assertEquals(new PlayerCommand(2, InputCommand.SELECT_PUMPED), handler.translate(keyPress(KeyEvent.VK_CLOSE_BRACKET)));
        assertEquals(new PlayerCommand(2, InputCommand.SELECT_REMOTE), handler.translate(keyPress(KeyEvent.VK_BACK_SLASH)));
        assertEquals(new PlayerCommand(2, InputCommand.KICK_BOMB), handler.translate(keyPress(KeyEvent.VK_SLASH)));
        assertEquals(
                new PlayerCommand(2, InputCommand.DETONATE),
                handler.translate(keyPress(KeyEvent.VK_SHIFT, KeyEvent.KEY_LOCATION_RIGHT))
        );
    }

    @Test
    void player1AndPlayer2KeyMapsHaveNoOverlap() {
        InputHandler handler = new InputHandler(GameMode.COOP);
        Map<Integer, Map<Integer, InputCommand>> maps = handler.getKeyMaps();

        Set<Integer> p1Keys = new HashSet<>(maps.get(InputHandler.PLAYER_1_ID).keySet());
        Set<Integer> p2Keys = maps.get(InputHandler.PLAYER_2_ID).keySet();
        p1Keys.retainAll(p2Keys);

        assertTrue(p1Keys.isEmpty(), "Keymap P1 dan P2 tidak boleh bentrok: " + p1Keys);
    }

    @Test
    void rejectsPlayer2KeysInSingleMode() {
        InputHandler handler = new InputHandler(GameMode.SINGLE);

        assertThrows(InvalidInputException.class, () -> handler.translate(keyPress(KeyEvent.VK_UP)));
        assertThrows(InvalidInputException.class, () -> handler.translate(keyPress(KeyEvent.VK_ENTER)));
        assertThrows(
                InvalidInputException.class,
                () -> handler.translate(keyPress(KeyEvent.VK_SHIFT, KeyEvent.KEY_LOCATION_RIGHT))
        );
    }

    @Test
    void throwsInvalidInputExceptionForUnknownOrNullInput() {
        InputHandler handler = new InputHandler(GameMode.COOP);

        assertThrows(InvalidInputException.class, () -> handler.translate(null));
        assertThrows(InvalidInputException.class, () -> handler.translate(keyPress(KeyEvent.VK_Z)));
        assertThrows(
                InvalidInputException.class,
                () -> handler.translate(keyPress(KeyEvent.VK_SHIFT, KeyEvent.KEY_LOCATION_LEFT))
        );
    }

    @Test
    void playerCommandValidatesArguments() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerCommand(0, InputCommand.MOVE_UP));
        assertThrows(NullPointerException.class, () -> new PlayerCommand(1, null));

        PlayerCommand cmd = new PlayerCommand(2, InputCommand.PLACE_BOMB);
        assertEquals(2, cmd.getPlayerId());
        assertEquals(InputCommand.PLACE_BOMB, cmd.getCommand());
    }
}
