package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public class PatrolEnemy extends NormalEnemy {
    public PatrolEnemy(Position spawnPos) {
        this(spawnPos, List.of(spawnPos));
    }

    public PatrolEnemy(Position spawnPos, List<Position> patrolPath) {
        super(spawnPos, patrolPath, DEFAULT_HEALTH, DEFAULT_SPEED, DEFAULT_SCORE);
    }

    @Override
    public void update(double dt, GameMap map, List<Player> players) {
        if (!accumulateStep(dt)) {
            return;
        }
        stepPatrol(map);
    }
}