package nangorblast.editor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import nangorblast.exception.InvalidMapException;

public class MapSerializer {

    public String toText(char[][] grid) {
        Objects.requireNonNull(grid, "grid tidak boleh null");
        if (grid.length == 0 || grid[0].length == 0) {
            throw new IllegalArgumentException("grid tidak boleh kosong");
        }
        int width = grid[0].length;
        StringBuilder sb = new StringBuilder();
        sb.append(width).append(' ').append(grid.length);
        for (char[] row : grid) {
            if (row == null || row.length != width) {
                throw new IllegalArgumentException("semua baris grid harus sama panjang");
            }
            sb.append('\n');
            for (int x = 0; x < width; x++) {
                if (x > 0) {
                    sb.append(' ');
                }
                sb.append(row[x]);
            }
        }
        return sb.toString();
    }

    public char[][] fromText(String text) throws InvalidMapException {
        if (text == null || text.isBlank()) {
            throw new InvalidMapException("Isi file map kosong");
        }
        List<String> lines = new ArrayList<>(text.lines().toList());
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            lines.remove(lines.size() - 1);
        }

        int[] size = parseHeader(lines.get(0));
        int width = size[0];
        int height = size[1];

        int rowCount = lines.size() - 1;
        if (rowCount != height) {
            throw new InvalidMapException("Jumlah baris map " + rowCount + " tidak sama dengan tinggi " + height);
        }

        char[][] grid = new char[height][width];
        for (int y = 0; y < height; y++) {
            String[] tokens = lines.get(y + 1).trim().split("\\s+");
            if (tokens.length != width) {
                throw new InvalidMapException("Baris " + (y + 1) + " berisi " + tokens.length
                        + " simbol, seharusnya " + width);
            }
            for (int x = 0; x < width; x++) {
                if (tokens[x].length() != 1) {
                    throw new InvalidMapException("Simbol tidak valid pada baris " + (y + 1)
                            + ", kolom " + (x + 1) + ": '" + tokens[x] + "'");
                }
                char c = tokens[x].charAt(0);
                TileSymbol.fromChar(c);
                grid[y][x] = c;
            }
        }
        return grid;
    }

    private int[] parseHeader(String header) throws InvalidMapException {
        String[] parts = header.trim().split("\\s+");
        if (parts.length != 2) {
            throw new InvalidMapException("Header map harus berformat '<lebar> <tinggi>', diterima: '" + header + "'");
        }
        try {
            int width = Integer.parseInt(parts[0]);
            int height = Integer.parseInt(parts[1]);
            if (width <= 0 || height <= 0) {
                throw new InvalidMapException("Ukuran map harus positif, diterima: " + width + " x " + height);
            }
            return new int[] {width, height};
        } catch (NumberFormatException e) {
            throw new InvalidMapException("Ukuran map pada header bukan angka: '" + header + "'", e);
        }
    }
}
