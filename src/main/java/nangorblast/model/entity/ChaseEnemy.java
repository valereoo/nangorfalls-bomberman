package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public class ChaseEnemy extends NormalEnemy {
    public static final int DEFAULT_AGGRO_RANGE = 6;
    public static final int CHASE_SCORE = 150;
    public static final double CHASE_SPEED = 2.5;

    private final int aggroRange;
    private ChaseState state = ChaseState.PATROL;

    public ChaseEnemy(Position spawnPos) {
        this(spawnPos, List.of(spawnPos), DEFAULT_AGGRO_RANGE);
    }

    public ChaseEnemy(Position spawnPos, List<Position> patrolPath, int aggroRange) {
        super(spawnPos, patrolPath, DEFAULT_HEALTH, CHASE_SPEED, CHASE_SCORE);
        this.aggroRange = Math.max(1, aggroRange);
    }

    public int getAggroRange() {
        return aggroRange;
    }

    public ChaseState getState() {
        return state;
    }

    @Override
    public void update(double dt, GameMap map, List<Player> players) {
        if (!accumulateStep(dt)) {
            return;
        }

        Player target = findNearestPlayerInRange(players);
        if (target != null && target.getPosition() != null) {
            this.state = ChaseState.CHASE;
            stepTowards(target.getPosition(), map);
        } else {
            this.state = ChaseState.PATROL;
            stepPatrol(map);
        }
    }

    private Player findNearestPlayerInRange(List<Player> players) {
        if (players == null || players.isEmpty() || position == null) {
            return null;
        }
        Player nearest = null;
        int bestDist = Integer.MAX_VALUE;

        for (Player p : players) {
            if (p == null || !p.isAlive() || p.getPosition() == null) {
                continue;
            }
            int dist = Math.abs(p.getPosition().getX() - position.getX())
                    + Math.abs(p.getPosition().getY() - position.getY());
            if (dist <= aggroRange && dist < bestDist) {
                bestDist = dist;
                nearest = p;
            }
        }
        return nearest;
    }

    private void stepTowards(Position targetPos, GameMap map) {
        int dx = targetPos.getX() - position.getX();
        int dy = targetPos.getY() - position.getY();

        if (Math.abs(dx) >= Math.abs(dy)) {
            if (dx != 0 && tryMoveDirection(dx > 0 ? Direction.RIGHT : Direction.LEFT, map)) {
                return;
            }
            if (dy != 0 && tryMoveDirection(dy > 0 ? Direction.DOWN : Direction.UP, map)) {
                return;
            }
        } else {
            if (dy != 0 && tryMoveDirection(dy > 0 ? Direction.DOWN : Direction.UP, map)) {
                return;
            }
            if (dx != 0 && tryMoveDirection(dx > 0 ? Direction.RIGHT : Direction.LEFT, map)) {
                return;
            }
        }

        for (Direction d : Direction.values()) {
            if (tryMoveDirection(d, map)) {
                return;
            }
        }
    }
}