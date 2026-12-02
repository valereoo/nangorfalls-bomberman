package nangorblast.editor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import nangorblast.exception.InvalidMapException;
import org.junit.jupiter.api.Test;

class TileSymbolTest {

    @Test
    void everySymbolRoundTripsThroughItsCharacter() throws InvalidMapException {
        for (TileSymbol symbol : TileSymbol.values()) {
            assertEquals(symbol, TileSymbol.fromChar(symbol.toChar()));
        }
    }

    @Test
    void charactersFollowTheSpecLegend() throws InvalidMapException {
        assertEquals(TileSymbol.INDESTRUCTIBLE, TileSymbol.fromChar('#'));
        assertEquals(TileSymbol.DESTRUCTIBLE, TileSymbol.fromChar('D'));
        assertEquals(TileSymbol.FLOOR, TileSymbol.fromChar('.'));
        assertEquals(TileSymbol.PLAYER_SPAWN, TileSymbol.fromChar('P'));
        assertEquals(TileSymbol.PLAYER2_SPAWN, TileSymbol.fromChar('2'));
        assertEquals(TileSymbol.ENEMY_SPAWN, TileSymbol.fromChar('E'));
        assertEquals(TileSymbol.BOSS_SPAWN, TileSymbol.fromChar('B'));
        assertEquals(TileSymbol.EXIT, TileSymbol.fromChar('X'));
        assertEquals(TileSymbol.WATER, TileSymbol.fromChar('W'));
        assertEquals(TileSymbol.SWITCH, TileSymbol.fromChar('S'));
        assertEquals(TileSymbol.GATE_CLOSED, TileSymbol.fromChar('G'));
        assertEquals(TileSymbol.GATE_OPEN, TileSymbol.fromChar('g'));
    }

    @Test
    void charactersAreUnique() {
        Set<Character> seen = new HashSet<>();
        for (TileSymbol symbol : TileSymbol.values()) {
            assertEquals(true, seen.add(symbol.toChar()), "karakter ganda: " + symbol.toChar());
        }
    }

    @Test
    void unknownCharacterIsRejected() {
        assertThrows(InvalidMapException.class, () -> TileSymbol.fromChar('Z'));
        assertThrows(InvalidMapException.class, () -> TileSymbol.fromChar(' '));
    }
}
