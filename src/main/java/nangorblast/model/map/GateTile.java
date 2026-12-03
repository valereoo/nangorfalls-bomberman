package nangorblast.model.map;

public class GateTile extends Tile {

    private volatile GateState state = GateState.CLOSED;
    private volatile boolean pendingClose;

    public GateState getState() {
        return state;
    }

    public boolean isPendingClose() {
        return pendingClose;
    }

    public synchronized void open() {
        state = GateState.OPEN;
        pendingClose = false;
    }

    public synchronized void requestClose(boolean occupied) {
        if (occupied) {
            pendingClose = true;
        } else {
            state = GateState.CLOSED;
            pendingClose = false;
        }
    }

    @Override
    public boolean isWalkable() {
        return state == GateState.OPEN;
    }

    @Override
    public boolean blocksExplosion() {
        return state == GateState.CLOSED;
    }
}
