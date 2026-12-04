package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ChaseEnemyTest {

    @Test
    void switchesBetweenPatrolAndChaseWithinThreeTiles() {
        GameMap map = new GameMap(8, 8);
        ChaseEnemy enemy = new ChaseEnemy(new Position(2, 2), List.of(new Position(2, 2), new Position(4, 2)), ChaseEnemy.DEFAULT_AGGRO_RANGE);
        assertEquals(3, enemy.getAggroRange());
        assertEquals(100, enemy.getScoreValue());
        assertEquals(ChaseState.PATROL, enemy.getState());

        // Player jauh (jarak 6) -> tetap PATROL
        Player farPlayer = new Player(new Position(6, 4));
        enemy.update(1.0, map, List.of(farPlayer));
        assertEquals(ChaseState.PATROL, enemy.getState());

        // Player dekat (jarak <= 3) -> berubah ke CHASE
        Player nearPlayer = new Player(new Position(enemy.getPosition().getX(), enemy.getPosition().getY() + 2));
        enemy.update(1.0, map, List.of(nearPlayer));
        assertEquals(ChaseState.CHASE, enemy.getState());
    }

    @Test
    void navigatesAroundObstacleUsingBfs() {
        GameMap map = new GameMap(7, 7);
        // Pasang dinding penghalang di (3,2) antara musuh (2,2) dan player (4,2)
        map.addBlock(new IndestructibleBlock(new Position(3, 2)));

        ChaseEnemy enemy = new ChaseEnemy(new Position(2, 2), List.of(new Position(2, 2)), 3);
        Player player = new Player(new Position(4, 2));

        enemy.update(1.0, map, List.of(player));
        assertEquals(ChaseState.CHASE, enemy.getState());
        assertNotEquals(new Position(3, 2), enemy.getPosition());
        assertNotEquals(new Position(2, 2), enemy.getPosition());
    }
}
