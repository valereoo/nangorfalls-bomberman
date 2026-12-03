package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public abstract class Enemy extends Character {
    protected int scoreValue;
    protected double moveTimer;

    protected Enemy(Position position, Direction direction, int health, double speed, int scoreValue) {
        super(position, direction, health, speed);
        this.scoreValue = scoreValue;
        this.moveTimer = 0.0;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    @Override
    public void update(double dt) {
        // Override pada subclass dengan konteks GameMap dan daftar Player
    }

    public abstract void update(double dt, GameMap map, List<Player> players);
}