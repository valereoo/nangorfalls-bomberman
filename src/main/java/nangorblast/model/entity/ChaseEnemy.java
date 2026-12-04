package nangorblast.model.entity;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public class ChaseEnemy extends NormalEnemy {
    public static final int DEFAULT_AGGRO_RANGE = 3;
    public static final int CHASE_SCORE = 100;
    public static final double CHASE_SPEED = 1.5;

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
            stepTowardsBfs(target.getPosition(), map);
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
            int dist = Math.abs(p.getPosition().getX() - position.getX()) + Math.abs(p.getPosition().getY() - position.getY());
            if (dist <= aggroRange && dist < bestDist) {
                bestDist = dist;
                nearest = p;
            }
        }
        return nearest;
    }

    // Cari langkah pertama menuju target memakai BFS di atas tile yang bisa dilewati
    private void stepTowardsBfs(Position targetPos, GameMap map) {
        if (position == null || targetPos == null || position.equals(targetPos)) {
            return;
        }

        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Direction> firstMove = new HashMap<>();
        queue.add(position);

        for (Direction d : Direction.values()) {
            Position next = position.move(d);
            if (next.equals(targetPos)) {
                tryMoveDirection(d, map);
                return;
            }
            if (isWalkableForEnemy(map, next) && !firstMove.containsKey(next)) {
                firstMove.put(next, d);
                queue.add(next);
            }
        }

        while (!queue.isEmpty()) {
            Position curr = queue.poll();
            Direction initialDir = firstMove.get(curr);
            if (initialDir == null) {
                continue;
            }
            for (Direction d : Direction.values()) {
                Position next = curr.move(d);
                if (next.equals(targetPos)) {
                    tryMoveDirection(initialDir, map);
                    return;
                }
                if (isWalkableForEnemy(map, next) && !firstMove.containsKey(next) && !next.equals(position)) {
                    firstMove.put(next, initialDir);
                    queue.add(next);
                }
            }
        }

        // Fallback ke patrol jika tidak ada jalur terbuka ke target
        stepPatrol(map);
    }
}
