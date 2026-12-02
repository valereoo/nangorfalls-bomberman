package nangorblast.model.common;

import java.util.Objects;

public abstract class GameObject {
    protected volatile Position position;
    protected volatile boolean active = true;

    protected GameObject(Position position) {
        this.position = Objects.requireNonNull(position, "position tidak boleh null");
    }

    public Position getPosition() {
        return position;
    }

    protected void setPosition(Position position) {
        this.position = Objects.requireNonNull(position, "position tidak boleh null");
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public abstract void update(double dt);
}
