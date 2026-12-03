package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class GameMapTest {

    private static GameMap newMap() {
        return new GameMap(14, 10);
    }

    @Test
    void hasTheRequestedSizeAndStartsWithFloor() {
        GameMap map = newMap();
        assertEquals(14, map.getWidth());
        assertEquals(10, map.getHeight());
        assertTrue(map.getTile(new Position(0, 0)) instanceof FloorTile);
        assertTrue(map.getTile(new Position(13, 9)) instanceof FloorTile);
    }

    @Test
    void nonPositiveSizeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GameMap(0, 10));
        assertThrows(IllegalArgumentException.class, () -> new GameMap(14, -1));
    }

    @Test
    void setTileReplacesTheTile() {
        GameMap map = newMap();
        WaterTile water = new WaterTile();
        map.setTile(new Position(3, 4), water);
        assertSame(water, map.getTile(new Position(3, 4)));
    }

    @Test
    void positionsOutsideTheGridAreRejected() {
        GameMap map = newMap();
        assertFalse(map.isInside(new Position(14, 0)));
        assertThrows(IllegalArgumentException.class, () -> map.getTile(new Position(-1, 0)));
        assertThrows(IllegalArgumentException.class, () -> map.setTile(new Position(0, 10), new FloorTile()));
        assertThrows(IllegalArgumentException.class, () -> map.setPlayerSpawn(new Position(20, 20)));
    }

    @Test
    void floorAndWaterAreWalkableButOutsideIsNot() {
        GameMap map = newMap();
        map.setTile(new Position(2, 2), new WaterTile());
        assertTrue(map.isWalkable(new Position(1, 1)));
        assertTrue(map.isWalkable(new Position(2, 2)));
        assertFalse(map.isWalkable(new Position(-1, 1)));
        assertFalse(map.isWalkable(new Position(14, 1)));
    }

    @Test
    void closedGateIsNotWalkableButOpenGateIs() {
        GameMap map = newMap();
        GateTile gate = new GateTile();
        map.setTile(new Position(5, 5), gate);
        assertFalse(map.isWalkable(new Position(5, 5)));
        gate.open();
        assertTrue(map.isWalkable(new Position(5, 5)));
    }

    @Test
    void activeBlockStopsWalkingAndDestroyedBlockDoesNot() {
        GameMap map = newMap();
        DestructibleBlock block = new DestructibleBlock(new Position(4, 4));
        map.addBlock(block);
        assertTrue(map.blockAt(new Position(4, 4)).isPresent());
        assertFalse(map.isWalkable(new Position(4, 4)));
        block.deactivate();
        assertTrue(map.blockAt(new Position(4, 4)).isEmpty());
        assertTrue(map.isWalkable(new Position(4, 4)));
    }

    @Test
    void blockAtIsEmptyWhereThereIsNoBlock() {
        assertTrue(newMap().blockAt(new Position(1, 1)).isEmpty());
    }

    @Test
    void getBlocksListsAllBlocks() {
        GameMap map = newMap();
        map.addBlock(new IndestructibleBlock(new Position(0, 0)));
        map.addBlock(new DestructibleBlock(new Position(1, 0)));
        assertEquals(2, map.getBlocks().size());
    }

    @Test
    void settingAGateTileRegistersItInTheController() {
        GameMap map = newMap();
        map.setTile(new Position(5, 3), new GateTile());
        map.setTile(new Position(4, 6), new GateTile());
        assertEquals(2, map.getGateController().size());
    }

    @Test
    void updateClosesAPendingGateOnceTheTileIsEmpty() {
        GameMap map = newMap();
        Position at = new Position(5, 3);
        GateTile gate = new GateTile();
        map.setTile(at, gate);
        gate.open();
        gate.requestClose(true);
        map.setOccupancy(p -> true);
        map.update(0.016);
        assertEquals(GateState.OPEN, gate.getState());
        map.setOccupancy(p -> false);
        map.update(0.016);
        assertEquals(GateState.CLOSED, gate.getState());
    }

    @Test
    void spawnsAreEmptyUntilSet() {
        GameMap map = newMap();
        assertTrue(map.getPlayerSpawn().isEmpty());
        assertTrue(map.getPlayer2Spawn().isEmpty());
        assertTrue(map.getBossSpawn().isEmpty());
        assertTrue(map.getExitPosition().isEmpty());
        assertTrue(map.getEnemySpawns().isEmpty());
    }

    @Test
    void spawnsAndExitAreStored() {
        GameMap map = newMap();
        map.setPlayerSpawn(new Position(1, 1));
        map.setPlayer2Spawn(new Position(12, 8));
        map.setBossSpawn(new Position(11, 6));
        map.setExitPosition(new Position(12, 1));
        map.addEnemySpawn(new Position(3, 5));
        map.addEnemySpawn(new Position(7, 7));
        assertEquals(new Position(1, 1), map.getPlayerSpawn().get());
        assertEquals(new Position(12, 8), map.getPlayer2Spawn().get());
        assertEquals(new Position(11, 6), map.getBossSpawn().get());
        assertEquals(new Position(12, 1), map.getExitPosition().get());
        assertEquals(2, map.getEnemySpawns().size());
    }

    @Test
    void enemySpawnListCannotBeChangedFromOutside() {
        GameMap map = newMap();
        assertThrows(UnsupportedOperationException.class, () -> map.getEnemySpawns().add(new Position(1, 1)));
    }
}
