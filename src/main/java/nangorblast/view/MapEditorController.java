package nangorblast.view;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class MapEditorController {
    public static final int EXPECTED_WIDTH = 14;
    public static final int EXPECTED_HEIGHT = 10;
    public static final int EXPECTED_PLAYER_COUNT = 1;
    public static final int EXPECTED_ENEMY_COUNT = 5;
    public static final int EXPECTED_BOSS_COUNT = 1;
    public static final int EXPECTED_EXIT_COUNT = 1;

    private static final Set<Character> ALLOWED_SYMBOLS = Set.of(
            '#', 'D', 'R', '.',
            'P', 'E', 'B', 'X',
            'W', 'S', 'G', 'g', 'H', 'I', 'L',
            '+', 'f', 's', 'S', 'r', 'h'
    );

    private static final Set<Character> WALKABLE_SYMBOLS = Set.of(
            '.', 'P', 'E', 'B', 'X',
            'W', 'S', 'g', 'H', 'I', 'L',
            '+', 'f', 's', 'r', 'h'
    );

    private final MapEditorView view;

    public MapEditorController(MapEditorView view) {
        this.view = view;
        if (this.view != null) {
            this.view.setController(this);
        }
    }

    public void onViewReady(MapEditorView readyView) {
        if (readyView != null) {
            readyView.refreshPreview();
            List<String> errors = validateGrid(readyView.getGridCopy());
            if (errors.isEmpty()) {
                readyView.setStatusMessage("Map valid (14x10, 1 P, 5 E, 1 B, 1 X, jalur tersedia).", true);
            } else {
                readyView.setStatusMessage("Belum valid: " + String.join("; ", errors), false);
            }
        }
    }

    public void handleTileClick(int x, int y, char symbol) {
        if (view == null) {
            return;
        }
        view.setTileAt(x, y, symbol);
        List<String> errors = validateGrid(view.getGridCopy());
        if (errors.isEmpty()) {
            view.setStatusMessage("Map valid (14x10, 1 P, 5 E, 1 B, 1 X, jalur tersedia).", true);
        } else {
            view.setStatusMessage("Belum valid: " + errors.get(0), false);
        }
    }

    public void handleReset() {
        if (view == null) {
            return;
        }
        view.initDefaultGrid();
        view.refreshPreview();
        view.setStatusMessage("Grid direset ke batas luar (#) dan lantai (.).", false);
    }

    public boolean handleValidate() {
        if (view == null) {
            return false;
        }
        List<String> errors = validateGrid(view.getGridCopy());
        if (errors.isEmpty()) {
            view.setStatusMessage("VALID: Map 14x10 memenuhi seluruh aturan spawn, exit, dan keterjangkauan jalur.", true);
            return true;
        }
        view.setStatusMessage("TIDAK VALID: " + String.join("; ", errors), false);
        return false;
    }

    public boolean handleSave() {
        if (view == null) {
            return false;
        }
        List<String> errors = validateGrid(view.getGridCopy());
        if (!errors.isEmpty()) {
            view.setStatusMessage("Gagal simpan - map belum valid: " + errors.get(0), false);
            return false;
        }
        File target = view.promptSaveFile();
        if (target == null) {
            return false;
        }
        try {
            saveToFile(target, view.getGridCopy());
            view.setStatusMessage("Map berhasil disimpan ke: " + target.getName(), true);
            return true;
        } catch (IOException ex) {
            view.setStatusMessage("Gagal menyimpan file: " + ex.getMessage(), false);
            return false;
        }
    }

    public boolean handleLoad() {
        if (view == null) {
            return false;
        }
        File source = view.promptLoadFile();
        if (source == null) {
            return false;
        }
        try {
            char[][] loaded = loadFromFile(source);
            view.setGrid(loaded);
            List<String> errors = validateGrid(loaded);
            if (errors.isEmpty()) {
                view.setStatusMessage("Map dimuat & valid: " + source.getName(), true);
            } else {
                view.setStatusMessage("Map dimuat dari " + source.getName() + " (catatan: " + errors.get(0) + ")", false);
            }
            return true;
        } catch (IOException | IllegalArgumentException ex) {
            view.setStatusMessage("Gagal memuat map: " + ex.getMessage(), false);
            return false;
        }
    }

    public List<String> validateGrid(char[][] grid) {
        List<String> errors = new ArrayList<>();
        if (grid == null || grid.length != EXPECTED_HEIGHT) {
            errors.add("Tinggi map harus " + EXPECTED_HEIGHT + " baris");
            return errors;
        }

        int playerCount = 0;
        int enemyCount = 0;
        int bossCount = 0;
        int exitCount = 0;
        int[] playerPos = null;
        int[] bossPos = null;
        int[] exitPos = null;

        for (int y = 0; y < EXPECTED_HEIGHT; y++) {
            if (grid[y] == null || grid[y].length != EXPECTED_WIDTH) {
                errors.add("Lebar map pada baris " + (y + 1) + " harus " + EXPECTED_WIDTH + " kolom");
                return errors;
            }
            for (int x = 0; x < EXPECTED_WIDTH; x++) {
                char ch = grid[y][x];
                if (!ALLOWED_SYMBOLS.contains(ch)) {
                    errors.add("Simbol tidak dikenal '" + ch + "' di (" + x + "," + y + ")");
                }
                if (ch == 'P') {
                    playerCount++;
                    playerPos = new int[]{x, y};
                } else if (ch == 'E') {
                    enemyCount++;
                } else if (ch == 'B') {
                    bossCount++;
                    bossPos = new int[]{x, y};
                } else if (ch == 'X') {
                    exitCount++;
                    exitPos = new int[]{x, y};
                }
            }
        }

        if (playerCount != EXPECTED_PLAYER_COUNT) {
            errors.add("Jumlah spawn Player ('P') harus tepat " + EXPECTED_PLAYER_COUNT + " (saat ini: " + playerCount + ")");
        }
        if (enemyCount != EXPECTED_ENEMY_COUNT) {
            errors.add("Jumlah spawn Normal Enemy ('E') harus tepat " + EXPECTED_ENEMY_COUNT + " (saat ini: " + enemyCount + ")");
        }
        if (bossCount != EXPECTED_BOSS_COUNT) {
            errors.add("Jumlah spawn Boss ('B') harus tepat " + EXPECTED_BOSS_COUNT + " (saat ini: " + bossCount + ")");
        }
        if (exitCount != EXPECTED_EXIT_COUNT) {
            errors.add("Jumlah Exit ('X') harus tepat " + EXPECTED_EXIT_COUNT + " (saat ini: " + exitCount + ")");
        }

        if (playerPos != null && (bossPos != null || exitPos != null)) {
            boolean[][] reachable = computeReachableWalkable(grid, playerPos[0], playerPos[1]);
            if (bossPos != null && !reachable[bossPos[1]][bossPos[0]]) {
                errors.add("Tidak ada jalur terbuka dari Player ('P') ke Boss ('B')");
            }
            if (exitPos != null && !reachable[exitPos[1]][exitPos[0]]) {
                errors.add("Tidak ada jalur terbuka dari Player ('P') ke Exit ('X')");
            }
        }

        return errors;
    }

    private boolean[][] computeReachableWalkable(char[][] grid, int startX, int startY) {
        boolean[][] visited = new boolean[EXPECTED_HEIGHT][EXPECTED_WIDTH];
        if (!isWalkableCell(grid[startY][startX])) {
            return visited;
        }
        Queue<int[]> queue = new ArrayDeque<>();
        visited[startY][startX] = true;
        queue.add(new int[]{startX, startY});

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int cx = curr[0];
            int cy = curr[1];
            for (int d = 0; d < 4; d++) {
                int nx = cx + dx[d];
                int ny = cy + dy[d];
                if (nx < 0 || nx >= EXPECTED_WIDTH || ny < 0 || ny >= EXPECTED_HEIGHT) {
                    continue;
                }
                if (visited[ny][nx]) {
                    continue;
                }
                if (!isWalkableCell(grid[ny][nx])) {
                    continue;
                }
                visited[ny][nx] = true;
                queue.add(new int[]{nx, ny});
            }
        }
        return visited;
    }

    private boolean isWalkableCell(char ch) {
        return WALKABLE_SYMBOLS.contains(ch);
    }

    public void saveToFile(File file, char[][] grid) throws IOException {
        List<String> validationErrors = validateGrid(grid);
        if (!validationErrors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", validationErrors));
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (int y = 0; y < EXPECTED_HEIGHT; y++) {
                StringBuilder line = new StringBuilder();
                for (int x = 0; x < EXPECTED_WIDTH; x++) {
                    line.append(grid[y][x]);
                    if (x < EXPECTED_WIDTH - 1) {
                        line.append(' ');
                    }
                }
                writer.write(line.toString());
                writer.newLine();
            }
        }
    }

    public char[][] loadFromFile(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    lines.add(trimmed);
                }
            }
        }
        if (lines.size() != EXPECTED_HEIGHT) {
            throw new IllegalArgumentException("Jumlah baris map harus " + EXPECTED_HEIGHT + " (ditemukan: " + lines.size() + ")");
        }

        char[][] result = new char[EXPECTED_HEIGHT][EXPECTED_WIDTH];
        for (int y = 0; y < EXPECTED_HEIGHT; y++) {
            String row = lines.get(y);
            String compact = row.replaceAll("\\s+", "");
            if (compact.length() != EXPECTED_WIDTH) {
                throw new IllegalArgumentException("Jumlah kolom pada baris " + (y + 1) + " harus " + EXPECTED_WIDTH);
            }
            for (int x = 0; x < EXPECTED_WIDTH; x++) {
                char ch = compact.charAt(x);
                if (!ALLOWED_SYMBOLS.contains(ch)) {
                    throw new IllegalArgumentException("Simbol tidak valid '" + ch + "' pada baris " + (y + 1));
                }
                result[y][x] = ch;
            }
        }
        return result;
    }
}