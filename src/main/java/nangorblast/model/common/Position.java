package nangorblast.model.common;

import java.util.Objects;

public record Position(int x, int y) {
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Position move(Direction d) {
        Objects.requireNonNull(d, "direction tidak boleh null");
        return new Position(x + d.dx(), y + d.dy());
    }

    public int distanceTo(Position other) {
        Objects.requireNonNull(other, "posisi tujuan tidak boleh null");
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    public boolean isInside(int width, int height) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }
}
