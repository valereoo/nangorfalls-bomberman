package nangorblast.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nangorblast.engine.GameState;

// Layar hasil akhir setelah menang (WIN) atau kalah (LOSE), lengkap dengan skor akhir
// Bagian : Valereo
public class GameOverView extends JPanel {
    private static final Color BG_COLOR = new Color(16, 22, 34);
    private static final Color WIN_COLOR = new Color(80, 220, 140);
    private static final Color LOSE_COLOR = new Color(235, 90, 90);
    private static final Color SCORE_COLOR = new Color(230, 238, 248);

    private Runnable onPlayAgain;
    private Runnable onMainMenu;

    private final JLabel titleLabel;
    private final JLabel scoreLabel;
    private final JButton playAgainButton;
    private final JButton mainMenuButton;

    public GameOverView() {
        this(null, null);
    }

    public GameOverView(Runnable onPlayAgain, Runnable onMainMenu) {
        this.onPlayAgain = onPlayAgain;
        this.onMainMenu = onMainMenu;

        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.ipadx = 80;

        titleLabel = new JLabel("GAME OVER", SwingConstants.CENTER);
        titleLabel.setForeground(LOSE_COLOR);
        titleLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
        gbc.gridy = 0;
        add(titleLabel, gbc);

        scoreLabel = new JLabel("Skor Akhir: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(SCORE_COLOR);
        scoreLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        gbc.gridy = 1;
        add(scoreLabel, gbc);

        playAgainButton = addActionButton(gbc, 2, "Main Lagi", new Color(40, 98, 186), () -> {
            if (this.onPlayAgain != null) {
                this.onPlayAgain.run();
            }
        });
        mainMenuButton = addActionButton(gbc, 3, "Main Menu", new Color(68, 76, 94), () -> {
            if (this.onMainMenu != null) {
                this.onMainMenu.run();
            }
        });
    }

    private JButton addActionButton(GridBagConstraints gbc, int row, String text, Color bg, Runnable action) {
        JButton btn = MainMenuView.createPixelButton(text, bg);
        btn.addActionListener(e -> action.run());
        gbc.gridy = row;
        add(btn, gbc);
        return btn;
    }

    // Perbarui judul dan skor setiap kali ronde berakhir
    public void updateResult(GameState state, int finalScore) {
        if (state == GameState.WIN) {
            titleLabel.setText("YOU WIN!");
            titleLabel.setForeground(WIN_COLOR);
        } else {
            titleLabel.setText("GAME OVER");
            titleLabel.setForeground(LOSE_COLOR);
        }
        scoreLabel.setText("Skor Akhir: " + finalScore);
        repaint();
    }

    public void setOnPlayAgain(Runnable onPlayAgain) {
        this.onPlayAgain = onPlayAgain;
    }

    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu;
    }

    public String getResultTitle() {
        return titleLabel.getText();
    }

    public String getScoreText() {
        return scoreLabel.getText();
    }

    public JButton getPlayAgainButton() {
        return playAgainButton;
    }

    public JButton getMainMenuButton() {
        return mainMenuButton;
    }
}
