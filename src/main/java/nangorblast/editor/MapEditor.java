package nangorblast.editor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.MapLoader;
import nangorblast.model.map.MapValidator;

public class MapEditor {

    public static final int WIDTH = MapValidator.REQUIRED_WIDTH;
    public static final int HEIGHT = MapValidator.REQUIRED_HEIGHT;

    private final MapSerializer serializer = new MapSerializer();
    private final MapLoader loader = new MapLoader();
    private final MapValidator validator = new MapValidator();
    private TileSymbol[][] cells;

    public MapEditor() {
        newMap();
    }

    public synchronized void newMap() {
        TileSymbol[][] fresh = new TileSymbol[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                boolean border = x == 0 || y == 0 || x == WIDTH - 1 || y == HEIGHT - 1;
                fresh[y][x] = border ? TileSymbol.INDESTRUCTIBLE : TileSymbol.FLOOR;
            }
        }
        cells = fresh;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }

    public synchronized TileSymbol getCell(int x, int y) {
        requireInside(x, y);
        return cells[y][x];
    }

    public synchronized void setCell(int x, int y, TileSymbol symbol) {
        requireInside(x, y);
        Objects.requireNonNull(symbol, "simbol tidak boleh null");
        cells[y][x] = symbol;
    }

    public synchronized void validate() throws InvalidMapException {
        GameMap map = loader.fromGrid(toGrid());
        validator.validate(map);
    }

    public synchronized void save(String path) throws InvalidMapException {
        Objects.requireNonNull(path);
        validate();
        Path file = Path.of(path);
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, serializer.toText(toGrid()) + "\n");
        } catch (IOException e) {
            throw new InvalidMapException("Gagal menyimpan map: " + path, e);
        }
    }

    public synchronized void load(String path) throws InvalidMapException {
        Objects.requireNonNull(path);
        String text;
        try {
            text = Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new InvalidMapException("Gagal membaca file map: " + path, e);
        }
        char[][] grid = serializer.fromText(text.replace("\r\n", "\n"));
        if (grid.length != HEIGHT || grid[0].length != WIDTH) {
            throw new InvalidMapException("Editor hanya menerima map " + WIDTH + " x " + HEIGHT);
        }
        TileSymbol[][] loaded = new TileSymbol[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                loaded[y][x] = TileSymbol.fromChar(grid[y][x]);
            }
        }
        cells = loaded;
    }

    private char[][] toGrid() {
        char[][] grid = new char[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                grid[y][x] = cells[y][x].toChar();
            }
        }
        return grid;
    }

    private void requireInside(int x, int y) {
        if (x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT) {
            throw new IllegalArgumentException("Sel di luar grid: " + x + "," + y);
        }
    }
}
