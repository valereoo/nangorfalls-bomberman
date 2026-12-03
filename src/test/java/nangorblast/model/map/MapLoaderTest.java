package nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.block.Block;
import nangorblast.model.common.Position;
import nangorblast.model.powerup.PowerUpFactory;
import nangorblast.model.powerup.PowerUpType;
import org.junit.jupiter.api.Test;

class MapLoaderTest {

    private static final String SMALL = String.join("\n",
            "5 3",
            "# # # # #",
            "# P D X #",
            "# # # # #");

    private static MapLoader loader() {
        return new MapLoader(new PowerUpFactory(new Random(1)));
    }

    @Test
    void buildsTheRightSizeAndBlocks() throws InvalidMapException {
        GameMap map = loader().fromText(SMALL);
        assertEquals(5, map.getWidth());
        assertEquals(3, map.getHeight());
        assertTrue(map.blockAt(new Position(0, 0)).get() instanceof IndestructibleBlock);
        assertTrue(map.blockAt(new Position(2, 1)).get() instanceof DestructibleBlock);
        assertTrue(map.blockAt(new Position(1, 1)).isEmpty());
    }

    @Test
    void readsSpawnsAndExit() throws InvalidMapException {
        GameMap map = loader().fromText(SMALL);
        assertEquals(new Position(1, 1), map.getPlayerSpawn().get());
        assertEquals(new Position(3, 1), map.getExitPosition().get());
        assertTrue(map.getTile(new Position(3, 1)) instanceof ExitTile);
        assertTrue(map.getBossSpawn().isEmpty());
        assertTrue(map.getPlayer2Spawn().isEmpty());
    }

    @Test
    void readsPlayer2EnemiesAndBoss() throws InvalidMapException {
        String text = String.join("\n", "5 1", "2 E E B .");
        GameMap map = loader().fromText(text);
        assertEquals(new Position(0, 0), map.getPlayer2Spawn().get());
        assertEquals(2, map.getEnemySpawns().size());
        assertEquals(new Position(3, 0), map.getBossSpawn().get());
    }

    @Test
    void readsWaterSwitchAndGates() throws InvalidMapException {
        String text = String.join("\n", "4 1", "W S G g");
        GameMap map = loader().fromText(text);
        assertTrue(map.getTile(new Position(0, 0)) instanceof WaterTile);
        assertTrue(map.getTile(new Position(1, 0)) instanceof SwitchTile);
        GateTile closed = (GateTile) map.getTile(new Position(2, 0));
        GateTile open = (GateTile) map.getTile(new Position(3, 0));
        assertEquals(GateState.CLOSED, closed.getState());
        assertEquals(GateState.OPEN, open.getState());
        assertEquals(2, map.getGateController().size());
    }

    @Test
    void theSwitchOfALoadedMapFlipsItsGates() throws InvalidMapException {
        GameMap map = loader().fromText(String.join("\n", "3 1", "S G ."));
        SwitchTile switchTile = (SwitchTile) map.getTile(new Position(0, 0));
        GateTile gate = (GateTile) map.getTile(new Position(1, 0));
        switchTile.trigger();
        assertEquals(GateState.OPEN, gate.getState());
    }

    @Test
    void exactlyOneDestructibleBlockHidesARemoteDetonator() throws InvalidMapException {
        String text = String.join("\n", "4 1", "D D D D");
        GameMap map = loader().fromText(text);
        int hidden = 0;
        for (Block block : map.getBlocks()) {
            DestructibleBlock destructible = (DestructibleBlock) block;
            if (destructible.getHiddenPowerUp().isPresent()) {
                hidden++;
                assertEquals(PowerUpType.REMOTE_DETONATOR, destructible.getHiddenPowerUp().get().getType());
                assertEquals(destructible.getPosition(), destructible.getHiddenPowerUp().get().getPosition());
            }
        }
        assertEquals(1, hidden);
    }

    @Test
    void mapWithoutDestructibleBlocksHidesNothing() throws InvalidMapException {
        GameMap map = loader().fromText(SMALL.replace("D", "."));
        for (Block block : map.getBlocks()) {
            assertFalse(block instanceof DestructibleBlock);
        }
    }

    @Test
    void windowsLineEndingsAreAccepted() throws InvalidMapException {
        GameMap map = loader().fromText(SMALL.replace("\n", "\r\n"));
        assertEquals(5, map.getWidth());
        assertEquals(new Position(1, 1), map.getPlayerSpawn().get());
    }

    @Test
    void secondPlayerSpawnIsRejected() {
        String text = String.join("\n", "3 1", "P P .");
        assertThrows(InvalidMapException.class, () -> loader().fromText(text));
    }

    @Test
    void secondBossSecondExitAndSecondPlayer2AreRejected() {
        assertThrows(InvalidMapException.class, () -> loader().fromText("2 1\nB B"));
        assertThrows(InvalidMapException.class, () -> loader().fromText("2 1\nX X"));
        assertThrows(InvalidMapException.class, () -> loader().fromText("2 1\n2 2"));
    }

    @Test
    void unknownSymbolAndBadSizeAreRejected() {
        assertThrows(InvalidMapException.class, () -> loader().fromText("2 1\n? ."));
        assertThrows(InvalidMapException.class, () -> loader().fromText("3 1\n. ."));
    }

    @Test
    void missingFileIsReportedAsInvalidMap() {
        assertThrows(InvalidMapException.class, () -> loader().load("config/tidak_ada.txt"));
    }

    @Test
    void loadsTheBlueResortMapFile() throws InvalidMapException {
        GameMap map = loader().load("config/map_blue_resort.txt");
        assertEquals(14, map.getWidth());
        assertEquals(10, map.getHeight());
        assertEquals(new Position(1, 1), map.getPlayerSpawn().get());
        assertEquals(new Position(11, 6), map.getBossSpawn().get());
        assertEquals(new Position(12, 1), map.getExitPosition().get());
        assertEquals(5, map.getEnemySpawns().size());
        assertEquals(2, map.getGateController().size());
        assertTrue(map.getTile(new Position(5, 3)) instanceof GateTile);
        assertTrue(map.getTile(new Position(3, 3)) instanceof SwitchTile);
        assertTrue(map.getTile(new Position(4, 2)) instanceof WaterTile);
    }
}
