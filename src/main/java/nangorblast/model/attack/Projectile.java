package nangorblast.model.attack;

import nangorblast.model.common.Direction;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public class Projectile extends GameObject {
    private final Direction moveDirection;
    private final Position targetPosition;
    private final double speedTilesPerSecond;
    private double moveProgress;
    private boolean finished;

    public Projectile(Position startPos, Direction moveDirection, Position targetPosition, double speedTilesPerSecond) {
        super(startPos == null ? null : new Position(startPos.getX(), startPos.getY()));
        this.moveDirection = moveDirection;
        this.targetPosition = targetPosition == null ? null : new Position(targetPosition.getX(), targetPosition.getY());
        this.speedTilesPerSecond = Math.max(1.0, speedTilesPerSecond);
        this.moveProgress = 0.0;
        this.finished = false;
    }

    public Direction getMoveDirection() {
        return moveDirection;
    }

    public Position getTargetPosition() {
        return targetPosition == null ? null : new Position(targetPosition.getX(), targetPosition.getY());
    }

    public boolean isFinished() {
        return finished;
    }

    @Override
    public void update(double dt) {
        if (finished || position == null || moveDirection == null) {
            finished = true;
            return;
        }

        moveProgress += speedTilesPerSecond * dt;
        while (moveProgress >= 1.0 && !finished) {
            moveProgress -= 1.0;
            Position next = stepOneTile(position, moveDirection);
            if (next.getX() < 0 || next.getY() < 0) {
                finished = true;
                break;
            }
            this.position = next;
            if (targetPosition != null
                    && position.getX() == targetPosition.getX()
                    && position.getY() == targetPosition.getY()) {
                finished = true;
            }
        }
    }

    public void stepWithGrid(double dt, AttackPattern.AttackGridQuery grid) {
        if (finished || position == null || moveDirection == null || grid == null) {
            finished = true;
            return;
        }

        moveProgress += speedTilesPerSecond * dt;
        while (moveProgress >= 1.0 && !finished) {
            moveProgress -= 1.0;
            Position next = stepOneTile(position, moveDirection);
            if (!grid.isInsideArena(next) || grid.isBlockingAttack(next)) {
                finished = true;
                break;
            }
            this.position = next;
            if (targetPosition != null
                    && position.getX() == targetPosition.getX()
                    && position.getY() == targetPosition.getY()) {
                finished = true;
            }
        }
    }

    private Position stepOneTile(Position current, Direction dir) {
        return switch (dir) {
            case UP -> new Position(current.getX(), current.getY() - 1);
            case DOWN -> new Position(current.getX(), current.getY() + 1);
            case LEFT -> new Position(current.getX() - 1, current.getY());
            case RIGHT -> new Position(current.getX() + 1, current.getY());
            default -> new Position(current.getX(), current.getY());
        };
    }
}