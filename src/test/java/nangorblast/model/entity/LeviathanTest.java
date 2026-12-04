package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LeviathanTest {

    @Test
    void hasSpecHealthScoreAndDoesNotWalkThroughWalls() {
        Position spawn = new Position(10, 5);
        Leviathan boss = new Leviathan(spawn);
        assertEquals(8, boss.getMaxHealth());
        assertEquals(8, boss.getHealth());
        assertEquals(500, boss.getScoreValue());

        GameMap map = new GameMap(14, 10);
        Player player = new Player(new Position(2, 5));
        boss.update(2.0, map, List.of(player));

        // Leviathan menghadap player tanpa nembus keluar dari posisi boss-nya
        assertEquals(spawn, boss.getPosition());
        assertEquals(Direction.LEFT, boss.getDirection());
    }
}
