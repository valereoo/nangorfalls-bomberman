package nangorblast.view;

import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import nangorblast.engine.GameMode;
import nangorblast.engine.GameState;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit test buat memastikan 4 Menu Views memicu callback dan update tampilan dengan benar
// Bagian : Valereo
class MenuViewsTest {

    @Test
    void mainMenuButtonsTriggerCallbacks() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        MainMenuView menu = new MainMenuView(null);
        AtomicReference<GameMode> selectedMode = new AtomicReference<>();
        AtomicBoolean customClicked = new AtomicBoolean(false);
        AtomicBoolean editorClicked = new AtomicBoolean(false);
        AtomicBoolean howToClicked = new AtomicBoolean(false);
        AtomicBoolean exitClicked = new AtomicBoolean(false);

        menu.setOnStartGame(selectedMode::set);
        menu.setOnChooseCustomMap(() -> customClicked.set(true));
        menu.setOnMapMaker(() -> editorClicked.set(true));
        menu.setOnHowToPlay(() -> howToClicked.set(true));
        menu.setOnExit(() -> exitClicked.set(true));

        menu.getSingleButton().doClick();
        assertEquals(GameMode.SINGLE, selectedMode.get());

        menu.getCoopButton().doClick();
        assertEquals(GameMode.COOP, selectedMode.get());

        menu.getCustomMapButton().doClick();
        menu.getMapMakerButton().doClick();
        menu.getHowToPlayButton().doClick();
        menu.getExitButton().doClick();

        assertTrue(customClicked.get());
        assertTrue(editorClicked.get());
        assertTrue(howToClicked.get());
        assertTrue(exitClicked.get());
    }

    @Test
    void howToPlayBackButtonTriggersCallback() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        AtomicBoolean backClicked = new AtomicBoolean(false);
        HowToPlayView view = new HowToPlayView(() -> backClicked.set(true));

        view.getBackButton().doClick();
        assertTrue(backClicked.get());
    }

    @Test
    void pauseViewButtonsTriggerCallbacks() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        AtomicBoolean resumed = new AtomicBoolean(false);
        AtomicBoolean restarted = new AtomicBoolean(false);
        AtomicBoolean wentToMenu = new AtomicBoolean(false);
        PauseView view = new PauseView(() -> resumed.set(true), () -> restarted.set(true), () -> wentToMenu.set(true));

        view.getResumeButton().doClick();
        view.getRestartButton().doClick();
        view.getMainMenuButton().doClick();

        assertTrue(resumed.get());
        assertTrue(restarted.get());
        assertTrue(wentToMenu.get());
    }

    @Test
    void gameOverViewUpdatesWinAndLoseResult() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        AtomicBoolean playAgain = new AtomicBoolean(false);
        AtomicBoolean mainMenu = new AtomicBoolean(false);
        GameOverView view = new GameOverView(() -> playAgain.set(true), () -> mainMenu.set(true));

        view.updateResult(GameState.WIN, 2450);
        assertEquals("YOU WIN!", view.getResultTitle());
        assertEquals("Skor Akhir: 2450", view.getScoreText());

        view.updateResult(GameState.LOSE, 800);
        assertEquals("GAME OVER", view.getResultTitle());
        assertEquals("Skor Akhir: 800", view.getScoreText());

        view.getPlayAgainButton().doClick();
        view.getMainMenuButton().doClick();
        assertTrue(playAgain.get());
        assertTrue(mainMenu.get());
    }
}
