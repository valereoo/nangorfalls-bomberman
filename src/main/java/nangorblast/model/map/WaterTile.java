package nangorblast.model.map;

public class WaterTile extends Tile {

    public static final double SPEED_MODIFIER = 0.5;

    @Override
    public double speedModifier() {
        return SPEED_MODIFIER;
    }
}
