package nangorblast.model.map;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import nangorblast.model.common.Position;

public class GateController {

    private final Map<Position, GateTile> gates = new LinkedHashMap<>();

    public synchronized void register(Position position, GateTile gate) {
        Objects.requireNonNull(position);
        Objects.requireNonNull(gate);
        gates.put(position, gate);
    }

    public synchronized int size() {
        return gates.size();
    }

    public synchronized void toggle(Predicate<Position> occupied) {
        Objects.requireNonNull(occupied);
        for (Map.Entry<Position, GateTile> entry : gates.entrySet()) {
            GateTile gate = entry.getValue();
            if (gate.getState() == GateState.CLOSED) {
                gate.open();
            } else {
                gate.requestClose(occupied.test(entry.getKey()));
            }
        }
    }

    public synchronized void update(Predicate<Position> occupied) {
        Objects.requireNonNull(occupied);
        for (Map.Entry<Position, GateTile> entry : gates.entrySet()) {
            GateTile gate = entry.getValue();
            if (gate.isPendingClose() && !occupied.test(entry.getKey())) {
                gate.requestClose(false);
            }
        }
    }
}
