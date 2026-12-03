package nangorblast.model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class PatrolEnemy extends Enemy {
    private final List<Position> patrolRoute;
    private int currentWaypointIndex;
    private boolean pingPong;
    private int stepDelta;

    public PatrolEnemy(Position startPosition, double speed, List<Position> route) {
        this(startPosition, speed, route, DEFAULT_NORMAL_ENEMY_SCORE, true);
    }

    public PatrolEnemy(
            Position startPosition,
            double speed,
            List<Position> route,
            int scoreValue,
            boolean pingPong) {
        super(copyPosition(startPosition), Direction.RIGHT, 1, speed, scoreValue);
        this.patrolRoute = copyRoute(route);
        this.currentWaypointIndex = 0;
        this.pingPong = pingPong;
        this.stepDelta = 1;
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

    public List<Position> getPatrolRoute() {
        return Collections.unmodifiableList(patrolRoute);
    }

    @Override
    public void update(double dt) {
        // Pergerakan berbasis grid/AI dipanggil melalui updateAI(playerPosition, grid)
    }

    @Override
    public void updateAI(Position playerPosition, GridQuery grid) {
        if (!alive || patrolRoute.isEmpty() || grid == null) {
            return;
        }

        Position target = patrolRoute.get(currentWaypointIndex);
        if (position.getX() == target.getX() && position.getY() == target.getY()) {
            advanceWaypoint();
            target = patrolRoute.get(currentWaypointIndex);
        }

        moveOneStepToward(target, grid);
    }

    protected void moveOneStepToward(Position target, GridQuery grid) {
        int dx = Integer.compare(target.getX(), position.getX());
        int dy = Integer.compare(target.getY(), position.getY());

        List<Position> candidates = new ArrayList<>(2);
        if (dx != 0) {
            candidates.add(new Position(position.getX() + dx, position.getY()));
        }
        if (dy != 0) {
            candidates.add(new Position(position.getX(), position.getY() + dy));
        }

        for (Position next : candidates) {
            if (grid.isWalkableForEnemy(next)) {
                updateDirection(next);
                this.position = next;
                return;
            }
        }
    }

    protected void updateDirection(Position next) {
        int dx = next.getX() - position.getX();
        int dy = next.getY() - position.getY();
        if (Math.abs(dx) >= Math.abs(dy)) {
            this.direction = dx >= 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            this.direction = dy >= 0 ? Direction.DOWN : Direction.UP;
        }
    }

    private void advanceWaypoint() {
        if (patrolRoute.size() <= 1) {
            currentWaypointIndex = 0;
            return;
        }
        if (pingPong) {
            if (currentWaypointIndex == patrolRoute.size() - 1) {
                stepDelta = -1;
            } else if (currentWaypointIndex == 0) {
                stepDelta = 1;
            }
            currentWaypointIndex += stepDelta;
        } else {
            currentWaypointIndex = (currentWaypointIndex + 1) % patrolRoute.size();
        }
    }
}