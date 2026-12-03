package nangorblast.model.entity;

import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public abstract class Enemy extends Character {
    public static final int DEFAULT_NORMAL_ENEMY_SCORE = 100;

    protected final int scoreValue;

    protected Enemy(Position position, Direction direction, int health, double speed, int scoreValue) {
        super(position, direction, health, speed);
        this.scoreValue = scoreValue;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    @Override
    public void takeDamage(int amount) {
        if (!alive || amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
        if (health <= 0) {
            alive = false;
        }
    }

    public abstract void updateAI(Position playerPosition, GridQuery grid);

    public interface GridQuery {
        int getWidth();
        int getHeight();
        boolean isWalkableForEnemy(Position pos);
    }
}