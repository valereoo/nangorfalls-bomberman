package nangorblast.editor;

import java.util.HashMap;
import java.util.Map;
import nangorblast.exception.InvalidMapException;

public enum TileSymbol {
    INDESTRUCTIBLE('#'),
    DESTRUCTIBLE('D'),
    FLOOR('.'),
    PLAYER_SPAWN('P'),
    PLAYER2_SPAWN('2'),
    ENEMY_SPAWN('E'),
    BOSS_SPAWN('B'),
    EXIT('X'),
    WATER('W'),
    SWITCH('S'),
    GATE_CLOSED('G'),
    GATE_OPEN('g');

    private static final Map<Character, TileSymbol> BY_CHAR = new HashMap<>();

    static {
        for (TileSymbol symbol : values()) {
            BY_CHAR.put(symbol.character, symbol);
        }
    }

    private final char character;

    TileSymbol(char character) {
        this.character = character;
    }

    public char toChar() {
        return character;
    }

    public static TileSymbol fromChar(char c) throws InvalidMapException {
        TileSymbol symbol = BY_CHAR.get(c);
        if (symbol == null) {
            throw new InvalidMapException("Simbol map tidak dikenal: '" + c + "'");
        }
        return symbol;
    }
}
