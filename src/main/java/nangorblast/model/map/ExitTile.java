package nangorblast.model.map;

public class ExitTile extends Tile {

    private volatile boolean active;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
