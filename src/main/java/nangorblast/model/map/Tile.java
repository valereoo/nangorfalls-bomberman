package nangorblast.model.map;

public abstract class Tile {

    public boolean isWalkable() {
        return true;
    }

    public boolean blocksExplosion() {
        return false;
    }

    public double speedModifier() {
        return 1.0;
    }
}
