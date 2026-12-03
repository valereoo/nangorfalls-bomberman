package nangorblast.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

// Overlay transparan saat permainan dijeda (arena game tetap kelihatan di belakangnya)
// Bagian : Valereo
public class PauseView extends JPanel {
    private static final Color OVERLAY_COLOR = new Color(10, 16, 28, 170);
    private static final Color CARD_COLOR = new Color(18, 26, 42, 232);
    private static final Color CARD_BORDER = new Color(242, 200, 75);
    private static final Color TITLE_COLOR = new Color(242, 200, 75);

    private Runnable onResume;
    private Runnable onRestart;
    private Runnable onMainMenu;

    private final JButton resumeButton;
    private final JButton restartButton;
    private final JButton mainMenuButton;

    public PauseView() {
        this(null, null, null);
    }

    public PauseView(Runnable onResume, Runnable onRestart, Runnable onMainMenu) {
        this.onResume = onResume;
        this.onRestart = onRestart;
        this.onMainMenu = onMainMenu;

        setLayout(new GridBagLayout());
        setOpaque(false);
        setFocusable(true);

        // Kotak kartu di tengah biar tombol pause tetap rapi dan gampang dibaca di atas arena game
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int p = 3;
                int w = getWidth();
                int h = getHeight();
                g2.setColor(CARD_COLOR);
                g2.fillRect(p, p, w - 2 * p, h - 2 * p);
                g2.setColor(CARD_BORDER);
                g2.fillRect(p, 0, w - 2 * p, p);
                g2.fillRect(p, h - p, w - 2 * p, p);
                g2.fillRect(0, p, p, h - 2 * p);
                g2.fillRect(w - p, p, p, h - 2 * p);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(22, 30, 26, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.ipadx = 80;

        JLabel title = new JLabel("GAME PAUSED", SwingConstants.CENTER);
        title.setForeground(TITLE_COLOR);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        gbc.gridy = 0;
        card.add(title, gbc);

        resumeButton = addPauseButton(card, gbc, 1, "Resume (ESC)", new Color(34, 130, 108), () -> {
            if (this.onResume != null) {
                this.onResume.run();
            }
        });
        restartButton = addPauseButton(card, gbc, 2, "Restart Level", new Color(40, 98, 186), () -> {
            if (this.onRestart != null) {
                this.onRestart.run();
            }
        });
        mainMenuButton = addPauseButton(card, gbc, 3, "Main Menu", new Color(175, 42, 54), () -> {
            if (this.onMainMenu != null) {
                this.onMainMenu.run();
            }
        });

        add(card);

        // Shortcut ESC buat langsung lanjut main lagi (hanya saat fokus sudah di PauseView biar tidak bentrok dengan ESC dari GamePanel)
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "resume");
        getActionMap().put("resume", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isVisible() && PauseView.this.onResume != null) {
                    PauseView.this.onResume.run();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(OVERLAY_COLOR);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    private JButton addPauseButton(JPanel container, GridBagConstraints gbc, int row, String text, Color bg, Runnable action) {
        JButton btn = MainMenuView.createPixelButton(text, bg);
        btn.addActionListener(e -> action.run());
        gbc.gridy = row;
        container.add(btn, gbc);
        return btn;
    }

    public void setOnResume(Runnable onResume) {
        this.onResume = onResume;
    }

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu;
    }

    public JButton getResumeButton() {
        return resumeButton;
    }

    public JButton getRestartButton() {
        return restartButton;
    }

    public JButton getMainMenuButton() {
        return mainMenuButton;
    }
}
