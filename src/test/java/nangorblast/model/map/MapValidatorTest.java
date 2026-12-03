package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import nangorblast.editor.MapSerializer;
import nangorblast.exception.InvalidMapException;
import org.junit.jupiter.api.Test;

class MapValidatorTest {

    private final MapValidator validator = new MapValidator();

    private static char[][] baseGrid() {
        char[][] g = new char[10][14];
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 14; x++) {
                boolean border = x == 0 || y == 0 || x == 13 || y == 9;
                g[y][x] = border ? '#' : '.';
            }
        }
        g[1][1] = 'P';
        g[1][12] = 'X';
        g[6][11] = 'B';
        g[2][3] = 'E';
        g[3][8] = 'E';
        g[5][2] = 'E';
        g[7][6] = 'E';
        g[8][12] = 'E';
        return g;
    }

    private static GameMap build(char[][] grid) throws InvalidMapException {
        String text = new MapSerializer().toText(grid);
        return new MapLoader().fromText(text);
    }

    private void assertInvalid(char[][] grid) throws InvalidMapException {
        GameMap map = build(grid);
        assertThrows(InvalidMapException.class, () -> validator.validate(map));
    }

    private static void wallOffExit(char[][] g) {
        g[1][11] = '#';
        g[2][11] = '#';
        g[2][12] = '#';
        g[2][13] = '#';
    }

    @Test
    void acceptsAValidMap() throws InvalidMapException {
        GameMap map = build(baseGrid());
        assertDoesNotThrow(() -> validator.validate(map));
    }

    @Test
    void acceptsTheBlueResortMapFile() throws InvalidMapException {
        GameMap map = new MapLoader().load("config/map_blue_resort.txt");
        assertDoesNotThrow(() -> validator.validate(map));
    }

    @Test
    void rejectsWrongSize() throws InvalidMapException {
        GameMap map = new MapLoader().fromText("5 3\n# # # # #\n# P . . #\n# # # # #");
        assertThrows(InvalidMapException.class, () -> validator.validate(map));
    }

    @Test
    void rejectsMissingPlayerBossOrExit() throws InvalidMapException {
        char[][] noPlayer = baseGrid();
        noPlayer[1][1] = '.';
        assertInvalid(noPlayer);
        char[][] noBoss = baseGrid();
        noBoss[6][11] = '.';
        assertInvalid(noBoss);
        char[][] noExit = baseGrid();
        noExit[1][12] = '.';
        assertInvalid(noExit);
    }

    @Test
    void rejectsWrongNumberOfEnemies() throws InvalidMapException {
        char[][] four = baseGrid();
        four[8][12] = '.';
        assertInvalid(four);
        char[][] six = baseGrid();
        six[4][4] = 'E';
        assertInvalid(six);
    }

    @Test
    void rejectsAnExitWalledOffByIndestructibleBlocks() throws InvalidMapException {
        char[][] g = baseGrid();
        wallOffExit(g);
        assertInvalid(g);
    }

    @Test
    void rejectsABossWalledOff() throws InvalidMapException {
        char[][] g = baseGrid();
        g[5][10] = '#';
        g[5][11] = '#';
        g[5][12] = '#';
        g[6][10] = '#';
        g[6][12] = '#';
        g[7][10] = '#';
        g[7][11] = '#';
        g[7][12] = '#';
        assertInvalid(g);
    }

    @Test
    void acceptsAnExitBehindDestructibleBlocks() throws InvalidMapException {
        char[][] g = baseGrid();
        wallOffExit(g);
        g[1][11] = 'D';
        g[2][11] = 'D';
        g[2][12] = 'D';
        g[2][13] = '#';
        GameMap map = build(g);
        assertDoesNotThrow(() -> validator.validate(map));
    }

    @Test
    void waterDoesNotBlockThePath() throws InvalidMapException {
        char[][] g = baseGrid();
        wallOffExit(g);
        g[1][11] = 'W';
        g[2][11] = 'W';
        g[2][12] = 'W';
        GameMap map = build(g);
        assertDoesNotThrow(() -> validator.validate(map));
    }

    @Test
    void acceptsAnExitBehindAGateWhenASwitchIsReachable() throws InvalidMapException {
        char[][] g = baseGrid();
        wallOffExit(g);
        g[1][11] = 'G';
        g[2][11] = '#';
        g[2][12] = '#';
        g[3][3] = 'S';
        GameMap map = build(g);
        assertDoesNotThrow(() -> validator.validate(map));
    }

    @Test
    void rejectsAnExitBehindAGateWithoutASwitch() throws InvalidMapException {
        char[][] g = baseGrid();
        wallOffExit(g);
        g[1][11] = 'G';
        assertInvalid(g);
    }

    @Test
    void rejectsAGateWhoseOnlySwitchIsBehindTheGate() throws InvalidMapException {
        char[][] g = baseGrid();
        wallOffExit(g);
        g[1][11] = 'G';
        g[1][10] = '#';
        g[2][10] = '#';
        g[0][12] = '#';
        g[2][12] = '#';
        g[2][13] = '#';
        g[2][11] = '#';
        g[1][12] = 'X';
        g[1][13] = 'S';
        assertInvalid(g);
    }

    @Test
    void loadRunsTheValidator() throws Exception {
        Path file = Files.createTempFile("map", ".txt");
        try {
            Files.writeString(file, "5 3\n# # # # #\n# P . . #\n# # # # #");
            String path = file.toString();
            assertThrows(InvalidMapException.class, () -> new MapLoader().load(path));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
