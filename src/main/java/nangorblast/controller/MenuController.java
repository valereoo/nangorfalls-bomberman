package nangorblast.controller;

import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import nangorblast.engine.Game;
import nangorblast.engine.GameMode;
import nangorblast.view.CustomMapDialog;
import nangorblast.view.MapEditorController;
import nangorblast.view.MapEditorView;

// Menangani semua aksi tombol dari layar MainMenuView
// Bagian : Valereo
public class MenuController {
    private final GameController gameController;
    private final Consumer<String> screenNavigator;

    public MenuController(GameController gameController, Consumer<String> screenNavigator) {
        this.gameController = gameController;
        this.screenNavigator = screenNavigator;
    }

    public void onStartGame(GameMode mode) {
        gameController.startGame(mode, Game.DEFAULT_MAP_PATH);
    }

    public void onChooseCustomMap() {
        CustomMapDialog.Selection selection = CustomMapDialog.chooseMapForPlay(null);
        if (selection != null && selection.file() != null) {
            gameController.startGame(selection.mode(), selection.file().getAbsolutePath());
        }
    }

    public void onMapMaker() {
        SwingUtilities.invokeLater(() -> {
            MapEditorView editorView = new MapEditorView();
            new MapEditorController(editorView);
            editorView.setLocationRelativeTo(null);
            editorView.setVisible(true);
        });
    }

    public void onHowToPlay() {
        if (screenNavigator != null) {
            screenNavigator.accept("HOW_TO_PLAY");
        }
    }

    public void onExit() {
        gameController.backToMenu();
        System.exit(0);
    }
}
