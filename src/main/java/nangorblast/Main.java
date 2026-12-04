package nangorblast;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.OverlayLayout;
import javax.swing.SwingUtilities;
import nangorblast.controller.GameController;
import nangorblast.controller.InputHandler;
import nangorblast.controller.MenuController;
import nangorblast.engine.Game;
import nangorblast.engine.GameMode;
import nangorblast.engine.GameState;
import nangorblast.view.DebugAdminDialog;
import nangorblast.view.GameOverView;
import nangorblast.view.GamePanel;
import nangorblast.view.HowToPlayView;
import nangorblast.view.HudPanel;
import nangorblast.view.MainMenuView;
import nangorblast.view.PauseView;
import nangorblast.view.SpriteRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Entry point aplikasi Nangor Blast dengan GUI Swing MVC dan CardLayout (IF2010 OOP 2026 - Kelompok C)
// Bagian : Valereo
public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Memulai Nangor Blast - Blue Resort...");
        SwingUtilities.invokeLater(Main::createAndShowGui);
    }

    private static void createAndShowGui() {
        SpriteRegistry sprites = new SpriteRegistry();
        Game game = new Game(GameMode.SINGLE, Game.DEFAULT_MAP_PATH);
        InputHandler inputHandler = new InputHandler(GameMode.SINGLE);

        HudPanel hudPanel = new HudPanel();
        GamePanel gamePanel = new GamePanel(sprites, hudPanel);
        JPanel gameContainer = new JPanel(new BorderLayout());
        gameContainer.add(hudPanel, BorderLayout.NORTH);
        gameContainer.add(gamePanel, BorderLayout.CENTER);

        MainMenuView mainMenuView = new MainMenuView(sprites);
        HowToPlayView howToPlayView = new HowToPlayView();
        PauseView pauseView = new PauseView();
        GameOverView gameOverView = new GameOverView();

        // Tumpuk PauseView transparan di atas gameContainer biar arena game tetap kelihatan saat pause
        JPanel gameWithPauseOverlay = new JPanel() {
            @Override
            public boolean isOptimizedDrawingEnabled() {
                return false;
            }
        };
        gameWithPauseOverlay.setLayout(new OverlayLayout(gameWithPauseOverlay));
        pauseView.setVisible(false);
        pauseView.setAlignmentX(0.5f);
        pauseView.setAlignmentY(0.5f);
        gameContainer.setAlignmentX(0.5f);
        gameContainer.setAlignmentY(0.5f);
        gameWithPauseOverlay.add(pauseView);
        gameWithPauseOverlay.add(gameContainer);

        CardLayout cards = new CardLayout();
        JPanel root = new JPanel(cards);
        root.add(mainMenuView, "MENU");
        root.add(howToPlayView, "HOW_TO_PLAY");
        root.add(gameWithPauseOverlay, "GAME");
        root.add(gameOverView, "GAME_OVER");

        GameController gameController = new GameController(game, gamePanel, inputHandler);
        gamePanel.setController(gameController);
        pauseView.setOnResume(gameController::resumeGame);
        pauseView.setOnRestart(gameController::restartGame);
        pauseView.setOnMainMenu(gameController::backToMenu);
        gameOverView.setOnPlayAgain(gameController::restartGame);
        gameOverView.setOnMainMenu(gameController::backToMenu);

        gameController.setScreenNavigator(card -> {
            if ("PAUSE".equals(card)) {
                cards.show(root, "GAME");
                pauseView.setVisible(true);
                gameWithPauseOverlay.revalidate();
                gameWithPauseOverlay.repaint();
                SwingUtilities.invokeLater(pauseView::requestFocusInWindow);
            } else {
                pauseView.setVisible(false);
                cards.show(root, card);
                if ("GAME".equals(card)) {
                    SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
                }
            }
        });
        gameController.setOnGameOverCallback(() -> gameOverView.updateResult(game.getGameState(), game.getScore()));

        MenuController menuController = new MenuController(gameController, card -> cards.show(root, card));
        mainMenuView.setOnStartGame(menuController::onStartGame);
        mainMenuView.setOnChooseCustomMap(menuController::onChooseCustomMap);
        mainMenuView.setOnMapMaker(menuController::onMapMaker);
        mainMenuView.setOnHowToPlay(menuController::onHowToPlay);
        mainMenuView.setOnExit(menuController::onExit);
        howToPlayView.setOnBack(() -> cards.show(root, "MENU"));

        JFrame frame = new JFrame("Nangor Blast - Blue Resort");
        List<Image> appIcons = buildAppIcons(sprites.get("bomb_normal"));
        if (!appIcons.isEmpty()) {
            frame.setIconImages(appIcons);
        }

        // Shortcut F12 untuk buka/tutup Debug Admin Mode saat uji coba atau demo
        DebugAdminDialog debugDialog = new DebugAdminDialog(frame, game, () -> {
            if (game.getGameState() == GameState.PLAYING) {
                gamePanel.requestFocusInWindow();
            }
        });
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0), "toggleDebugAdmin");
        root.getActionMap().put("toggleDebugAdmin", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (debugDialog.isVisible()) {
                    debugDialog.setVisible(false);
                } else {
                    debugDialog.setLocation(frame.getX() + frame.getWidth() + 8, frame.getY());
                    debugDialog.setVisible(true);
                }
                if (game.getGameState() == GameState.PLAYING) {
                    SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
                }
            }
        });

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        frame.setMinimumSize(new Dimension(800, 640));
        frame.setPreferredSize(new Dimension(860, 680));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        cards.show(root, "MENU");
    }

    private static List<Image> buildAppIcons(Image base) {
        List<Image> icons = new ArrayList<>();
        if (base == null) {
            return icons;
        }
        int[] sizes = new int[]{16, 32, 48, 64};
        for (int size : sizes) {
            BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = scaled.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(base, 0, 0, size, size, null);
            g2.dispose();
            icons.add(scaled);
        }
        return icons;
    }
}
