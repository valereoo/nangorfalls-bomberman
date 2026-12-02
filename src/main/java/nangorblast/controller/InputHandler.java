package nangorblast.controller;

import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import nangorblast.engine.GameMode;
import nangorblast.exception.InvalidInputException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Menerjemahkan KeyEvent menjadi PlayerCommand dengan dukungan dual keymap untuk Local Co-op (B04).
 * Tombol yang tidak terdaftar akan melempar InvalidInputException (F09.1.2).
 * Pemilik modul: Anggota 4 (Valereo Jibril Al Buchori).
 */
public class InputHandler {
    private static final Logger log = LoggerFactory.getLogger(InputHandler.class);

    public static final int PLAYER_1_ID = 1;
    public static final int PLAYER_2_ID = 2;

    private final Map<Integer, Map<Integer, InputCommand>> keyMaps;
    private volatile GameMode mode;

    /**
     * Membuat InputHandler dengan pemetaan default untuk Player 1 dan Player 2 (mode COOP).
     */
    public InputHandler() {
        this(GameMode.COOP);
    }

    /**
     * Membuat InputHandler dengan mode permainan tertentu (SINGLE atau COOP).
     */
    public InputHandler(GameMode mode) {
        this.mode = Objects.requireNonNull(mode, "GameMode tidak boleh null");
        this.keyMaps = new LinkedHashMap<>();
        this.keyMaps.put(PLAYER_1_ID, createDefaultPlayer1KeyMap());
        this.keyMaps.put(PLAYER_2_ID, createDefaultPlayer2KeyMap());
    }

    private static Map<Integer, InputCommand> createDefaultPlayer1KeyMap() {
        Map<Integer, InputCommand> map = new HashMap<>();
        map.put(KeyEvent.VK_W, InputCommand.MOVE_UP);
        map.put(KeyEvent.VK_S, InputCommand.MOVE_DOWN);
        map.put(KeyEvent.VK_A, InputCommand.MOVE_LEFT);
        map.put(KeyEvent.VK_D, InputCommand.MOVE_RIGHT);
        map.put(KeyEvent.VK_B, InputCommand.PLACE_BOMB);
        map.put(KeyEvent.VK_SPACE, InputCommand.PLACE_BOMB);
        map.put(KeyEvent.VK_1, InputCommand.SELECT_NORMAL);
        map.put(KeyEvent.VK_N, InputCommand.SELECT_NORMAL);
        map.put(KeyEvent.VK_2, InputCommand.SELECT_PUMPED);
        map.put(KeyEvent.VK_E, InputCommand.SELECT_PUMPED);
        map.put(KeyEvent.VK_3, InputCommand.SELECT_REMOTE);
        map.put(KeyEvent.VK_R, InputCommand.SELECT_REMOTE);
        map.put(KeyEvent.VK_Q, InputCommand.DETONATE);
        map.put(KeyEvent.VK_K, InputCommand.KICK_BOMB);
        map.put(KeyEvent.VK_P, InputCommand.PAUSE);
        map.put(KeyEvent.VK_ESCAPE, InputCommand.PAUSE);
        return map;
    }

    private static Map<Integer, InputCommand> createDefaultPlayer2KeyMap() {
        Map<Integer, InputCommand> map = new HashMap<>();
        map.put(KeyEvent.VK_UP, InputCommand.MOVE_UP);
        map.put(KeyEvent.VK_DOWN, InputCommand.MOVE_DOWN);
        map.put(KeyEvent.VK_LEFT, InputCommand.MOVE_LEFT);
        map.put(KeyEvent.VK_RIGHT, InputCommand.MOVE_RIGHT);
        map.put(KeyEvent.VK_ENTER, InputCommand.PLACE_BOMB);
        map.put(KeyEvent.VK_OPEN_BRACKET, InputCommand.SELECT_NORMAL);
        map.put(KeyEvent.VK_CLOSE_BRACKET, InputCommand.SELECT_PUMPED);
        map.put(KeyEvent.VK_BACK_SLASH, InputCommand.SELECT_REMOTE);
        map.put(KeyEvent.VK_SLASH, InputCommand.KICK_BOMB);
        return map;
    }

    /**
     * Menerjemahkan KeyEvent Swing menjadi PlayerCommand sesuai keymap masing-masing pemain.
     * Khusus Right Shift diterjemahkan menjadi DETONATE untuk Player 2 pada mode COOP.
     */
    public PlayerCommand translate(KeyEvent e) throws InvalidInputException {
        if (e == null) {
            throw new InvalidInputException("KeyEvent tidak boleh null.");
        }

        int keyCode = e.getKeyCode();

        // Right Shift khusus untuk Remote Detonate Player 2 di mode Co-op
        if (keyCode == KeyEvent.VK_SHIFT && e.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
            if (mode == GameMode.COOP) {
                return new PlayerCommand(PLAYER_2_ID, InputCommand.DETONATE);
            }
            log.warn("Tombol Player 2 (Right Shift) ditekan pada mode SINGLE.");
            throw new InvalidInputException("Tombol Player 2 tidak aktif pada mode SINGLE.");
        }

        return translateKeyCode(keyCode);
    }

    /**
     * Menerjemahkan kode tombol (KeyEvent.VK_*) menjadi PlayerCommand sesuai mode aktif.
     */
    public PlayerCommand translateKeyCode(int keyCode) throws InvalidInputException {
        Map<Integer, InputCommand> p1Map = keyMaps.get(PLAYER_1_ID);
        if (p1Map != null && p1Map.containsKey(keyCode)) {
            return new PlayerCommand(PLAYER_1_ID, p1Map.get(keyCode));
        }

        if (mode == GameMode.COOP) {
            Map<Integer, InputCommand> p2Map = keyMaps.get(PLAYER_2_ID);
            if (p2Map != null && p2Map.containsKey(keyCode)) {
                return new PlayerCommand(PLAYER_2_ID, p2Map.get(keyCode));
            }
        }

        String keyText = KeyEvent.getKeyText(keyCode);
        log.warn("Tombol keyboard tidak dikenali: {} (keyCode={})", keyText, keyCode);
        throw new InvalidInputException("Input tombol tidak dikenali: " + keyText);
    }

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = Objects.requireNonNull(mode, "GameMode tidak boleh null");
    }

    public Map<Integer, Map<Integer, InputCommand>> getKeyMaps() {
        Map<Integer, Map<Integer, InputCommand>> copy = new LinkedHashMap<>();
        for (Map.Entry<Integer, Map<Integer, InputCommand>> entry : keyMaps.entrySet()) {
            copy.put(entry.getKey(), Collections.unmodifiableMap(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }
}
