package nangorblast.editor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.map.MapLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MapEditorTest {

    private static void fillValidMap(MapEditor editor) {
        editor.setCell(1, 1, TileSymbol.PLAYER_SPAWN);
        editor.setCell(12, 1, TileSymbol.EXIT);
        editor.setCell(11, 6, TileSymbol.BOSS_SPAWN);
        editor.setCell(3, 2, TileSymbol.ENEMY_SPAWN);
        editor.setCell(8, 3, TileSymbol.ENEMY_SPAWN);
        editor.setCell(2, 5, TileSymbol.ENEMY_SPAWN);
        editor.setCell(6, 7, TileSymbol.ENEMY_SPAWN);
        editor.setCell(12, 8, TileSymbol.ENEMY_SPAWN);
    }

    @Test
    void newMapHasAnIndestructibleFenceAndFloorInside() {
        MapEditor editor = new MapEditor();
        assertEquals(14, editor.getWidth());
        assertEquals(10, editor.getHeight());
        assertEquals(TileSymbol.INDESTRUCTIBLE, editor.getCell(0, 0));
        assertEquals(TileSymbol.INDESTRUCTIBLE, editor.getCell(13, 9));
        assertEquals(TileSymbol.INDESTRUCTIBLE, editor.getCell(7, 0));
        assertEquals(TileSymbol.INDESTRUCTIBLE, editor.getCell(0, 5));
        assertEquals(TileSymbol.FLOOR, editor.getCell(1, 1));
        assertEquals(TileSymbol.FLOOR, editor.getCell(12, 8));
    }

    @Test
    void newMapResetsEarlierEdits() {
        MapEditor editor = new MapEditor();
        editor.setCell(5, 5, TileSymbol.WATER);
        editor.newMap();
        assertEquals(TileSymbol.FLOOR, editor.getCell(5, 5));
    }

    @Test
    void setCellChangesOneCell() {
        MapEditor editor = new MapEditor();
        editor.setCell(4, 4, TileSymbol.DESTRUCTIBLE);
        assertEquals(TileSymbol.DESTRUCTIBLE, editor.getCell(4, 4));
        assertEquals(TileSymbol.FLOOR, editor.getCell(4, 5));
    }

    @Test
    void cellsOutsideTheGridAreRejected() {
        MapEditor editor = new MapEditor();
        assertThrows(IllegalArgumentException.class, () -> editor.setCell(-1, 0, TileSymbol.FLOOR));
        assertThrows(IllegalArgumentException.class, () -> editor.setCell(14, 0, TileSymbol.FLOOR));
        assertThrows(IllegalArgumentException.class, () -> editor.setCell(0, 10, TileSymbol.FLOOR));
        assertThrows(IllegalArgumentException.class, () -> editor.getCell(0, -1));
    }

    @Test
    void nullSymbolIsRejected() {
        MapEditor editor = new MapEditor();
        assertThrows(NullPointerException.class, () -> editor.setCell(1, 1, null));
    }

    @Test
    void anEmptyMapIsNotValid() {
        assertThrows(InvalidMapException.class, () -> new MapEditor().validate());
    }

    @Test
    void aCompleteMapIsValid() {
        MapEditor editor = new MapEditor();
        fillValidMap(editor);
        assertDoesNotThrow(editor::validate);
    }

    @Test
    void saveRefusesAnInvalidMapAndWritesNothing(@TempDir Path dir) {
        MapEditor editor = new MapEditor();
        Path file = dir.resolve("map.txt");
        assertThrows(InvalidMapException.class, () -> editor.save(file.toString()));
        assertFalse(Files.exists(file));
    }

    @Test
    void savedMapCanBeLoadedByTheGameLoader(@TempDir Path dir) throws InvalidMapException {
        MapEditor editor = new MapEditor();
        fillValidMap(editor);
        Path file = dir.resolve("map.txt");
        editor.save(file.toString());
        assertDoesNotThrow(() -> new MapLoader().load(file.toString()));
    }

    @Test
    void saveCreatesMissingFolders(@TempDir Path dir) throws InvalidMapException {
        MapEditor editor = new MapEditor();
        fillValidMap(editor);
        Path file = dir.resolve("a").resolve("b").resolve("map.txt");
        editor.save(file.toString());
        assertEquals(true, Files.exists(file));
    }

    @Test
    void loadRestoresWhatWasSaved(@TempDir Path dir) throws InvalidMapException {
        MapEditor first = new MapEditor();
        fillValidMap(first);
        first.setCell(5, 5, TileSymbol.WATER);
        Path file = dir.resolve("map.txt");
        first.save(file.toString());
        MapEditor second = new MapEditor();
        second.load(file.toString());
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 14; x++) {
                assertEquals(first.getCell(x, y), second.getCell(x, y));
            }
        }
    }

    @Test
    void loadRejectsAMapOfAnotherSize(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("small.txt");
        Files.writeString(file, "3 3\n# # #\n# P #\n# # #");
        MapEditor editor = new MapEditor();
        assertThrows(InvalidMapException.class, () -> editor.load(file.toString()));
    }

    @Test
    void loadRejectsUnknownSymbolsAndKeepsTheOldGrid(@TempDir Path dir) throws IOException {
        MapEditor editor = new MapEditor();
        editor.setCell(5, 5, TileSymbol.WATER);
        Path file = dir.resolve("bad.txt");
        Files.writeString(file, "2 1\n? .");
        assertThrows(InvalidMapException.class, () -> editor.load(file.toString()));
        assertEquals(TileSymbol.WATER, editor.getCell(5, 5));
    }

    @Test
    void loadReportsAMissingFile() {
        assertThrows(InvalidMapException.class, () -> new MapEditor().load("config/custom/tidak_ada.txt"));
    }

    @Test
    void theSampleCustomMapIsValidAndOpensInTheEditor() throws InvalidMapException {
        assertDoesNotThrow(() -> new MapLoader().load("config/custom/contoh_map.txt"));
        MapEditor editor = new MapEditor();
        editor.load("config/custom/contoh_map.txt");
        assertEquals(TileSymbol.PLAYER_SPAWN, editor.getCell(1, 1));
        assertEquals(TileSymbol.EXIT, editor.getCell(11, 1));
        assertEquals(TileSymbol.BOSS_SPAWN, editor.getCell(11, 7));
        assertDoesNotThrow(editor::validate);
    }
}
