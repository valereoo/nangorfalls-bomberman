package nangorblast.engine;

import nangorblast.controller.InputCommand;
import nangorblast.controller.PlayerCommand;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.common.Position;
import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.Player;
import nangorblast.model.map.ExitTile;
import nangorblast.model.map.GameMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit test buat alur Game (Single, Co-op, pause/resume, dan kondisi WIN/LOSE)
// Bagian : Valereo
class GameTest {

    @Test
    void initializesDefaultMapInSingleAndCoopMode() throws InvalidMapException {
        Game single = new Game(GameMode.SINGLE, Game.DEFAULT_MAP_PATH);
        single.initialize();
        assertEquals(GameState.PLAYING, single.getGameState());
        assertEquals(1, single.getPlayers().size());
        assertNotNull(single.findBoss());

        Game coop = new Game(GameMode.COOP, Game.DEFAULT_MAP_PATH);
        coop.initialize();
        assertEquals(2, coop.getPlayers().size());
    }

    @Test
    void winsWhenAllEnemiesDefeatedInSingleAndBossDefeatedInCoop() throws InvalidMapException {
        // Mode SINGLE (F09.4): seluruh musuh termasuk Boss harus kalah agar Exit aktif
        Game single = new Game(GameMode.SINGLE, Game.DEFAULT_MAP_PATH);
        single.initialize();

        GameMap singleMap = single.getCurrentMap();
        Position singleExit = singleMap.getExitPosition().orElseThrow();
        ExitTile singleExitTile = (ExitTile) singleMap.getTile(singleExit);
        assertFalse(singleExitTile.isActive());

        BossEnemy singleBoss = single.findBoss();
        assertNotNull(singleBoss);
        singleBoss.takeDamage(999);
        singleBoss.deactivate();
        single.onEnemyDefeated(singleBoss);
        single.checkGameOver();
        assertFalse(singleExitTile.isActive());

        single.debugKillNormalEnemies();
        assertTrue(singleExitTile.isActive());

        Player p1 = single.getPlayers().get(0);
        p1.moveTo(singleExit);
        single.checkGameOver();
        assertEquals(GameState.WIN, single.getGameState());
        assertTrue(single.getScore() > 500);

        // Mode COOP: seluruh musuh & Boss harus kalah agar Exit aktif, lalu minimal 1 player masuk Exit = WIN
        Game coop = new Game(GameMode.COOP, Game.DEFAULT_MAP_PATH);
        coop.initialize();
        GameMap coopMap = coop.getCurrentMap();
        Position coopExit = coopMap.getExitPosition().orElseThrow();
        ExitTile coopExitTile = (ExitTile) coopMap.getTile(coopExit);

        BossEnemy coopBoss = coop.findBoss();
        assertNotNull(coopBoss);
        coopBoss.takeDamage(999);
        coopBoss.deactivate();
        coop.onEnemyDefeated(coopBoss);
        coop.checkGameOver();
        assertFalse(coopExitTile.isActive());

        coop.debugKillNormalEnemies();
        assertTrue(coopExitTile.isActive());

        coop.getPlayers().get(0).moveTo(coopExit);
        coop.checkGameOver();
        assertEquals(GameState.WIN, coop.getGameState());
    }

    @Test
    void pauseResumeAndLoseOnTimerZero() throws InvalidMapException {
        Game game = new Game(GameMode.SINGLE, Game.DEFAULT_MAP_PATH);
        game.initialize();

        game.handleCommand(new PlayerCommand(1, InputCommand.PAUSE));
        assertEquals(GameState.PAUSED, game.getGameState());

        game.handleCommand(new PlayerCommand(1, InputCommand.PAUSE));
        assertEquals(GameState.PLAYING, game.getGameState());

        for (int i = 0; i < Game.INITIAL_TIMER_SECONDS; i++) {
            game.decrementTimer();
        }
        assertEquals(GameState.LOSE, game.getGameState());
    }
}
