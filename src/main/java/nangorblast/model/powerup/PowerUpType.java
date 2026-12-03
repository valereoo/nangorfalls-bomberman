package nangorblast.model.powerup;

public enum PowerUpType {
    BOMB_UP('+'),
    FIRE_UP('f'),
    SPEED_UP('S'),
    REMOTE_DETONATOR('r'),
    HEART('h');

    private final char symbol;

    PowerUpType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}