package nangorblast.editor;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import nangorblast.exception.InvalidMapException;
import org.junit.jupiter.api.Test;

class MapSerializerTest {

    private final MapSerializer serializer = new MapSerializer();

    @Test
    void readsTheBlueResortMapFile() throws IOException, InvalidMapException {
        String text = Files.readString(Path.of("config", "map_blue_resort.txt"));
        char[][] grid = serializer.fromText(text);

        assertEquals(10, grid.length);
        assertEquals(14, grid[0].length);
        assertEquals('#', grid[0][0]);
        assertEquals('P', grid[1][1]);
        assertEquals('X', grid[1][12]);
        assertEquals('B', grid[6][11]);
    }

    @Test
    void writingWhatWasReadGivesTheSameFile() throws IOException, InvalidMapException {
        String text = Files.readString(Path.of("config", "map_blue_resort.txt"));
        char[][] grid = serializer.fromText(text);

        assertEquals(text.replace("\r\n", "\n").strip(), serializer.toText(grid));
        assertArrayEquals(grid, serializer.fromText(serializer.toText(grid)));
    }

    @Test
    void toTextWritesHeaderAndSpacedRows() {
        char[][] grid = {{'#', '.'}, {'D', 'P'}};
        assertEquals("2 2\n# .\nD P", serializer.toText(grid));
    }

    @Test
    void fromTextToleratesTrailingBlankLinesAndWindowsLineEndings() throws InvalidMapException {
        char[][] grid = serializer.fromText("2 1\r\n# .\r\n\r\n");
        assertArrayEquals(new char[][] {{'#', '.'}}, grid);
    }

    @Test
    void toTextRejectsNullEmptyAndRaggedGrids() {
        assertThrows(NullPointerException.class, () -> serializer.toText(null));
        assertThrows(IllegalArgumentException.class, () -> serializer.toText(new char[0][0]));
        assertThrows(IllegalArgumentException.class, () -> serializer.toText(new char[][] {{'#', '#'}, {'#'}}));
    }

    @Test
    void fromTextRejectsEmptyText() {
        assertThrows(InvalidMapException.class, () -> serializer.fromText(null));
        assertThrows(InvalidMapException.class, () -> serializer.fromText("   \n"));
    }

    @Test
    void fromTextRejectsBadHeaders() {
        assertThrows(InvalidMapException.class, () -> serializer.fromText("14\n# #"));
        assertThrows(InvalidMapException.class, () -> serializer.fromText("a b\n# #"));
        assertThrows(InvalidMapException.class, () -> serializer.fromText("0 1\n# #"));
        assertThrows(InvalidMapException.class, () -> serializer.fromText("2 -1\n# #"));
    }

    @Test
    void fromTextRejectsWrongRowCount() {
        assertThrows(InvalidMapException.class, () -> serializer.fromText("2 2\n# ."));
        assertThrows(InvalidMapException.class, () -> serializer.fromText("2 1\n# .\n# ."));
    }

    @Test
    void fromTextRejectsWrongColumnCount() {
        assertThrows(InvalidMapException.class, () -> serializer.fromText("3 1\n# ."));
        assertThrows(InvalidMapException.class, () -> serializer.fromText("2 1\n# . #"));
    }

    @Test
    void fromTextRejectsMultiCharacterTokens() {
        assertThrows(InvalidMapException.class, () -> serializer.fromText("2 1\n## ."));
    }

    @Test
    void fromTextRejectsUnknownSymbols() {
        assertThrows(InvalidMapException.class, () -> serializer.fromText("2 1\n# Z"));
    }
}
