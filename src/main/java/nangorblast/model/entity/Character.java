package nangorblast.model.entity;

import nangorblast.model.common.Direction;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public abstract class Character extends GameObject {
    protected Direction direction;
    protected int health;
    protected double speed;
    protected boolean alive = true;

    protected Character(Position position, Direction direction, int health, double speed) {
        super(position);
        this.direction = direction;
        this.health = health;
        this.speed = speed;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public abstract void takeDamage(int amount);
}