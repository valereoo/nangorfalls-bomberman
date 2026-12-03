package nangorblast.model.entity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class ChaseEnemy extends Enemy {
    public enum ChaseState {
        PATROL,
        CHASE
    }

    public static final int DETECTION_RADIUS = 3;

    private final List<Position> patrolRoute;
    private ChaseState state;
    private int currentWaypointIndex;

    public ChaseEnemy(Position startPosition, double speed, List<Position> route) {
        this(startPosition, speed, route, DEFAULT_NORMAL_ENEMY_SCORE);
    }

    public ChaseEnemy(Position startPosition, double speed, List<Position> route, int scoreValue) {
        super(copyPosition(startPosition), Direction.LEFT, 1, speed, scoreValue);
        this.patrolRoute = copyRoute(route);
        this.state = ChaseState.PATROL;
        this.currentWaypointIndex = 0;
    }

    private static Position copyPosition(Position pos) {
        return pos == null ? null : new Position(pos.getX(), pos.getY());
    }

    private static List<Position> copyRoute(List<Position> route) {
        if (route == null || route.isEmpty()) {
            return Collections.emptyList();
        }
        List<Position> copied = new ArrayList<>();
        for (Position p : route) {
            if (p != null) {
                copied.add(new Position(p.getX(), p.getY()));
            }
        }
        return copied;
    }

    public ChaseState getState() {
        return state;
    }

    public boolean isPlayerInDetectionRange(Position playerPosition) {
        if (playerPosition == null || position == null) {
            return false;
        }
        int manhattanDistance = Math.abs(playerPosition.getX() - position.getX())
                + Math.abs(playerPosition.getY() - position.getY());
        return manhattanDistance <= DETECTION_RADIUS;
    }

    @Override
    public void update(double dt) {
        // Pergerakan berbasis grid/AI dipanggil melalui updateAI(playerPosition, grid)
    }

    @Override
    public void updateAI(Position playerPosition, GridQuery grid) {
        if (!alive || grid == null) {
            return;
        }

        if (playerPosition != null && isPlayerInDetectionRange(playerPosition)) {
            this.state = ChaseState.CHASE;
            Position nextStep = findNextStepBfs(position, playerPosition, grid);
            if (nextStep != null) {
                updateDirection(nextStep);
                this.position = nextStep;
            }
            return;
        }

        this.state = ChaseState.PATROL;
        if (patrolRoute.isEmpty()) {
            return;
        }

        Position target = patrolRoute.get(currentWaypointIndex);
        if (position.getX() == target.getX() && position.getY() == target.getY()) {
            currentWaypointIndex = (currentWaypointIndex + 1) % patrolRoute.size();
            target = patrolRoute.get(currentWaypointIndex);
        }

        Position nextStep = findNextStepBfs(position, target, grid);
        if (nextStep != null) {
            updateDirection(nextStep);
            this.position = nextStep;
        }
    }

    public Position findNextStepBfs(Position start, Position goal, GridQuery grid) {
        if (start == null || goal == null || grid == null) {
            return null;
        }
        if (start.getX() == goal.getX() && start.getY() == goal.getY()) {
            return null;
        }

        int width = grid.getWidth();
        int height = grid.getHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }

        Queue<Position> queue = new ArrayDeque<>();
        Map<String, Position> parentMap = new HashMap<>();
        boolean[][] visited = new boolean[height][width];

        if (!inBounds(start.getX(), start.getY(), width, height)) {
            return null;
        }

        visited[start.getY()][start.getX()] = true;
        queue.add(copyPosition(start));

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        Position foundGoal = null;

        while (!queue.isEmpty()) {
            Position curr = queue.poll();
            if (curr.getX() == goal.getX() && curr.getY() == goal.getY()) {
                foundGoal = curr;
                break;
            }

            for (int i = 0; i < 4; i++) {
                int nx = curr.getX() + dx[i];
                int ny = curr.getY() + dy[i];
                if (!inBounds(nx, ny, width, height) || visited[ny][nx]) {
                    continue;
                }

                Position nextPos = new Position(nx, ny);
                boolean isGoalTile = (nx == goal.getX() && ny == goal.getY());
                if (!grid.isWalkableForEnemy(nextPos) && !isGoalTile) {
                    continue;
                }

                visited[ny][nx] = true;
                parentMap.put(key(nx, ny), curr);
                queue.add(nextPos);
            }
        }

        if (foundGoal == null) {
            return null;
        }

        Position step = foundGoal;
        while (parentMap.containsKey(key(step.getX(), step.getY()))) {
            Position parent = parentMap.get(key(step.getX(), step.getY()));
            if (parent.getX() == start.getX() && parent.getY() == start.getY()) {
                return step;
            }
            step = parent;
        }

        return null;
    }

    private boolean inBounds(int x, int y, int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private String key(int x, int y) {
        return x + "," + y;
    }

    private void updateDirection(Position next) {
        int dx = next.getX() - position.getX();
        int dy = next.getY() - position.getY();
        if (Math.abs(dx) >= Math.abs(dy)) {
            this.direction = dx >= 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            this.direction = dy >= 0 ? Direction.DOWN : Direction.UP;
        }
    }
}