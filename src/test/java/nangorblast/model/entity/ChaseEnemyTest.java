package nangorblast.model.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

class ChaseEnemyTest {

    private Enemy.GridQuery openGrid(int width, int height) {
        return new Enemy.GridQuery() {
            @Override
            public int getWidth() {
                return width;
            }

            @Override
            public int getHeight() {
                return height;
            }

            @Override
            public boolean isWalkableForEnemy(Position pos) {
                return pos.getX() >= 0 && pos.getX() < width
                        && pos.getY() >= 0 && pos.getY() < height;
            }
        };
    }

    @Test
    void testInitialStateAndDetectionRange() {
        Position start = new Position(4, 4);
        ChaseEnemy enemy = new ChaseEnemy(start, 2.0, List.of(new Position(4, 4), new Position(6, 4)));

        assertEquals(ChaseEnemy.ChaseState.PATROL, enemy.getState());
        assertTrue(enemy.isPlayerInDetectionRange(new Position(6, 5))); // jarak Manhattan = 3
        assertFalse(enemy.isPlayerInDetectionRange(new Position(7, 5))); // jarak Manhattan = 4
    }

    @Test
    void testPatrolMovesAlongRouteWhenPlayerOutOfRange() {
        List<Position> route = List.of(new Position(2, 2), new Position(4, 2));
        ChaseEnemy enemy = new ChaseEnemy(new Position(2, 2), 2.0, route);
        Enemy.GridQuery grid = openGrid(8, 8);

        // Sudah di waypoint (2, 2), updateAI akan beralih ke (4, 2) dan melangkah ke (3, 2)
        enemy.updateAI(new Position(7, 7), grid);

        assertEquals(ChaseEnemy.ChaseState.PATROL, enemy.getState());
        assertEquals(new Position(3, 2), enemy.getPosition());
        assertEquals(Direction.RIGHT, enemy.getDirection());
    }

    @Test
    void testChaseSwitchesStateAndStepsTowardPlayer() {
        ChaseEnemy enemy = new ChaseEnemy(new Position(2, 2), 2.0, List.of(new Position(2, 2)));
        Enemy.GridQuery grid = openGrid(8, 8);

        enemy.updateAI(new Position(4, 2), grid);

        assertEquals(ChaseEnemy.ChaseState.CHASE, enemy.getState());
        assertEquals(new Position(3, 2), enemy.getPosition());
        assertEquals(Direction.RIGHT, enemy.getDirection());
    }
}