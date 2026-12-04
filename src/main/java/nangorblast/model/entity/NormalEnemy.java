package nangorblast.model.entity;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public abstract class NormalEnemy extends Enemy {
    public static final int DEFAULT_HEALTH = 1;
    public static final int DEFAULT_SCORE = 100;
    public static final double DEFAULT_SPEED = 2.0;

    protected final List<Position> patrolPath;
    protected int patrolIndex;
    protected boolean patrolForward = true;

    protected NormalEnemy(Position spawnPos, List<Position> patrolPath, int health, double speed, int scoreValue) {
        super(spawnPos, Direction.RIGHT, health, speed, scoreValue);
        this.patrolPath = (patrolPath != null && !patrolPath.isEmpty())
                ? new ArrayList<>(patrolPath)
                : List.of(spawnPos);
        this.patrolIndex = 0;
    }

    protected boolean accumulateStep(double dt) {
        if (!isAlive() || speed <= 0.0) {
            return false;
        }
        moveTimer += Math.max(0.0, dt);
        double stepInterval = 1.0 / speed;
        if (moveTimer >= stepInterval) {
            moveTimer -= stepInterval;
            return true;
        }
        return false;
    }

    protected boolean tryMoveDirection(Direction dir, GameMap map) {
        if (dir == null || position == null || map == null) {
            return false;
        }
        Position next = position.move(dir);
        if (isWalkableForEnemy(map, next)) {
            this.position = next;
            this.direction = dir;
            return true;
        }
        return false;
    }

    protected void stepPatrol(GameMap map) {
        if (patrolPath.size() <= 1) {
            for (Direction d : Direction.values()) {
                if (tryMoveDirection(d, map)) {
                    return;
                }
            }
            return;
        }

        Position target = patrolPath.get(patrolIndex);
        if (position != null && position.equals(target)) {
            if (patrolForward) {
                if (patrolIndex + 1 >= patrolPath.size()) {
                    patrolForward = false;
                    patrolIndex = Math.max(0, patrolIndex - 1);
                } else {
                    patrolIndex++;
                }
            } else {
                if (patrolIndex - 1 < 0) {
                    patrolForward = true;
                    patrolIndex = Math.min(patrolPath.size() - 1, patrolIndex + 1);
                } else {
                    patrolIndex--;
                }
            }
            target = patrolPath.get(patrolIndex);
        }

        int dx = Integer.compare(target.getX(), position.getX());
        int dy = Integer.compare(target.getY(), position.getY());
        if (dx != 0 && tryMoveDirection(dx > 0 ? Direction.RIGHT : Direction.LEFT, map)) {
            return;
        }
        if (dy != 0 && tryMoveDirection(dy > 0 ? Direction.DOWN : Direction.UP, map)) {
            return;
        }
        for (Direction d : Direction.values()) {
            if (tryMoveDirection(d, map)) {
                return;
            }
        }
    }

    protected boolean isWalkableForEnemy(GameMap map, Position pos) {
        if (map == null || pos == null) {
            return false;
        }
        int width = invokeInt(map, -1, "getWidth", "getCols");
        int height = invokeInt(map, -1, "getHeight", "getRows");
        if (width > 0 && height > 0) {
            if (pos.getX() < 0 || pos.getY() < 0 || pos.getX() >= width || pos.getY() >= height) {
                return false;
            }
        }

        Boolean byPos = invokeBooleanWithPos(map, pos, "isWalkableForEnemy", "isWalkable", "canWalk", "isPassable");
        if (byPos != null) {
            return byPos;
        }

        Boolean byXY = invokeBooleanWithXY(map, pos.getX(), pos.getY(), "isWalkable", "canWalk", "isPassable");
        return byXY != null ? byXY : true;
    }

    private static int invokeInt(Object target, int fallback, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res instanceof Number n) {
                    return n.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return fallback;
    }

    private static Boolean invokeBooleanWithPos(Object target, Position pos, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name, Position.class);
                Object res = m.invoke(target, pos);
                if (res instanceof Boolean b) {
                    return b;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    private static Boolean invokeBooleanWithXY(Object target, int x, int y, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name, int.class, int.class);
                Object res = m.invoke(target, x, y);
                if (res instanceof Boolean b) {
                    return b;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }
}