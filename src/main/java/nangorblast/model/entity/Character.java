package nangorblast.model.entity;

import java.util.Objects;
import nangorblast.model.common.Direction;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public abstract class Character extends GameObject {
    protected Direction direction;
    protected int health;
    protected int maxHealth;
    protected double speed;
    protected boolean active = true;

    protected Character(Position position, Direction direction, int health, double speed) {
        super(position);
        this.direction = (direction != null) ? direction : Direction.DOWN;
        this.maxHealth = Math.max(1, health);
        this.health = this.maxHealth;
        this.speed = Math.max(0.0, speed);
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        if (direction != null) {
            this.direction = direction;
        }
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = Math.max(0.0, speed);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isAlive() {
        return active && health > 0;
    }

    public void takeDamage(int amount) {
        if (!isAlive() || amount <= 0) {
            return;
        }
        this.health = Math.max(0, this.health - amount);
        if (this.health == 0) {
            this.active = false;
        }
    }

    public void heal(int amount) {
        if (!isAlive() || amount <= 0) {
            return;
        }
        this.health = Math.min(this.maxHealth, this.health + amount);
    }

    public void moveTo(Position nextPos) {
        if (nextPos != null) {
            setPosition(Objects.requireNonNull(nextPos));
        }
    }
}