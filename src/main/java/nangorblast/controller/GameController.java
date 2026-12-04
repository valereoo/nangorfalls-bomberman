package nangorblast.controller;

import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import nangorblast.engine.BombMapLoop;
import nangorblast.engine.EnemyLoop;
import nangorblast.engine.Game;
import nangorblast.engine.GameEngine;
import nangorblast.engine.GameMode;
import nangorblast.engine.GameState;
import nangorblast.engine.PlayerActionLoop;
import nangorblast.engine.RenderLoop;
import nangorblast.engine.TimerLoop;
import nangorblast.exception.InvalidMapException;
import nangorblast.view.GamePanel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Penghubung antara input GUI Swing dengan Game dan 5 thread GameLoop di GameEngine
// Bagian : Valereo
public class GameController {
    private static final Logger log = LoggerFactory.getLogger(GameController.class);

    private static final int END_TRANSITION_MS = 1200;

    private final Game game;
    private final GamePanel gamePanel;
    private final InputHandler inputHandler;

    private GameEngine engine;
    private PlayerActionLoop playerLoop;
    private Timer endTransitionTimer;
    private Consumer<String> screenNavigator;
    private Runnable onGameOverCallback;

    public GameController(Game game, GamePanel gamePanel, InputHandler inputHandler) {
        this.game = game;
        this.gamePanel = gamePanel;
        this.inputHandler = inputHandler;
        this.game.setStateListener(this::onGameStateChanged);
    }

    public void setScreenNavigator(Consumer<String> screenNavigator) {
        this.screenNavigator = screenNavigator;
    }

    public void setOnGameOverCallback(Runnable onGameOverCallback) {
        this.onGameOverCallback = onGameOverCallback;
    }

    // Oper perintah pemain ke antrean PlayerActionLoop (atau langsung pause/resume)
    public void handleInput(PlayerCommand command) {
        if (command == null) {
            return;
        }
        if (command.getCommand() == InputCommand.PAUSE) {
            if (game.getGameState() == GameState.PLAYING) {
                pauseGame();
            } else if (game.getGameState() == GameState.PAUSED) {
                resumeGame();
            }
            return;
        }
        if (playerLoop != null && game.getGameState() == GameState.PLAYING) {
            playerLoop.enqueue(command);
        }
    }

    public void startGame() {
        startGame(game.getMode(), game.getMapPath());
    }

    public void startGame(GameMode mode, String mapPath) {
        cancelEndTransition();
        stopEngine();
        game.setMode(mode);
        game.setMapPath(mapPath);
        inputHandler.setMode(mode);

        try {
            game.initialize();
        } catch (InvalidMapException e) {
            log.error("Gagal memuat map {}: {}", mapPath, e.getMessage());
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(gamePanel, "Map tidak valid:\n" + e.getMessage(), "Nangor Blast - Error Map", JOptionPane.ERROR_MESSAGE));
            navigate("MENU");
            return;
        }

        playerLoop = new PlayerActionLoop(game);
        engine = new GameEngine();
        engine.registerLoop("player-loop", playerLoop);
        engine.registerLoop("enemy-loop", new EnemyLoop(game));
        engine.registerLoop("bomb-loop", new BombMapLoop(game));
        engine.registerLoop("timer-loop", new TimerLoop(game));
        engine.registerLoop("render-loop", new RenderLoop(game, gamePanel::render));
        engine.start();

        navigate("GAME");
    }

    public void pauseGame() {
        game.pause();
        navigate("PAUSE");
    }

    public void resumeGame() {
        game.resume();
        navigate("GAME");
    }

    public void restartGame() {
        startGame(game.getMode(), game.getMapPath());
    }

    public void backToMenu() {
        cancelEndTransition();
        stopEngine();
        navigate("MENU");
    }

    private void onGameStateChanged(GameState state) {
        if (state == GameState.WIN || state == GameState.LOSE) {
            stopEngine();
            SwingUtilities.invokeLater(() -> {
                cancelEndTransition();
                gamePanel.startEndSequence(state, END_TRANSITION_MS);
                endTransitionTimer = new Timer(END_TRANSITION_MS, e -> {
                    gamePanel.clearEndSequence();
                    if (onGameOverCallback != null) {
                        onGameOverCallback.run();
                    }
                    navigate("GAME_OVER");
                });
                endTransitionTimer.setRepeats(false);
                endTransitionTimer.start();
            });
        }
    }

    private void cancelEndTransition() {
        if (endTransitionTimer != null) {
            endTransitionTimer.stop();
            endTransitionTimer = null;
        }
        if (gamePanel != null) {
            gamePanel.clearEndSequence();
        }
    }

    private void stopEngine() {
        if (engine != null) {
            engine.stop();
            engine = null;
        }
        playerLoop = null;
    }

    private void navigate(String card) {
        if (screenNavigator != null) {
            SwingUtilities.invokeLater(() -> screenNavigator.accept(card));
        }
    }

    public Game getGame() {
        return game;
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }
}
