package nangorblast.model.map;

import java.util.Objects;

public class SwitchTile extends Tile {

    private final Runnable toggleAction;

    public SwitchTile(Runnable toggleAction) {
        this.toggleAction = Objects.requireNonNull(toggleAction);
    }

    public void trigger() {
        toggleAction.run();
    }
}
