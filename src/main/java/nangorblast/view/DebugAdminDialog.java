package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.util.function.BooleanSupplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import nangorblast.engine.Game;

// Panel Debug / Admin Mode (tekan F12) untuk uji coba & demo fitur dengan cepat
// Bagian : Valereo
public class DebugAdminDialog extends JDialog {
    private static final Color BG_DARK = new Color(16, 22, 34);
    private static final Color BORDER_OUTLINE = new Color(10, 14, 24);
    private static final Color ACCENT_GOLD = new Color(242, 200, 75);
    private static final Color COLOR_ON = new Color(34, 148, 92);
    private static final Color COLOR_OFF = new Color(64, 72, 92);
    private static final Color COLOR_ACTION = new Color(40, 98, 186);
    private static final Color COLOR_WARN = new Color(175, 42, 54);
    private static final Color COLOR_GOLD_BTN = new Color(160, 110, 26);

    private final Runnable focusReturn;

    public DebugAdminDialog(Window owner, Game game, Runnable focusReturn) {
        super(owner, "Debug Admin Mode", ModalityType.MODELESS);
        this.focusReturn = focusReturn;

        setResizable(false);
        setAlwaysOnTop(true);

        JPanel root = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int p = 3;
                int w = getWidth();
                int h = getHeight();
                g2.setColor(BORDER_OUTLINE);
                g2.fillRect(0, 0, w, h);
                g2.setColor(BG_DARK);
                g2.fillRect(p, p, w - 2 * p, h - 2 * p);
                g2.setColor(ACCENT_GOLD);
                g2.fillRect(2 * p, 2 * p, w - 4 * p, p);
                g2.fillRect(2 * p, h - 3 * p, w - 4 * p, p);
                g2.fillRect(2 * p, 2 * p, p, h - 4 * p);
                g2.fillRect(w - 3 * p, 2 * p, p, h - 4 * p);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("DEBUG / ADMIN MODE (F12)", SwingConstants.CENTER);
        title.setForeground(ACCENT_GOLD);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        root.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 1, 0, 8));
        grid.setOpaque(false);

        addToggle(grid, "God Mode", game::isGodMode, () -> game.setGodMode(!game.isGodMode()));
        addToggle(grid, "Freeze Enemies", game::isFreezeEnemies, () -> game.setFreezeEnemies(!game.isFreezeEnemies()));
        addToggle(grid, "Freeze Timer", game::isFreezeTimer, () -> game.setFreezeTimer(!game.isFreezeTimer()));

        addAction(grid, "Max All Power-Ups + Remote", COLOR_GOLD_BTN, game::debugMaxPowerUps);
        addAction(grid, "+3 Bomb Kick Quota (B02)", COLOR_ACTION, game::debugAddKick);
        addAction(grid, "Make Boss Vulnerable (4s)", COLOR_GOLD_BTN, game::debugMakeBossVulnerable);

        // 4 tombol pemicu varian serangan Boss Leviathan (2x2 biar ringkas)
        JPanel attackRow1 = new JPanel(new GridLayout(1, 2, 6, 0));
        attackRow1.setOpaque(false);
        addAction(attackRow1, "TailSplash", COLOR_ACTION, () -> game.debugTriggerBossAttack(0));
        addAction(attackRow1, "AnglerSmash", COLOR_ACTION, () -> game.debugTriggerBossAttack(1));
        grid.add(attackRow1);

        JPanel attackRow2 = new JPanel(new GridLayout(1, 2, 6, 0));
        attackRow2.setOpaque(false);
        addAction(attackRow2, "BubbleAttack", COLOR_ACTION, () -> game.debugTriggerBossAttack(2));
        addAction(attackRow2, "Tsunami", COLOR_ACTION, () -> game.debugTriggerBossAttack(3));
        grid.add(attackRow2);

        addAction(grid, "Damage Boss (-2 HP)", COLOR_ACTION, () -> game.debugDamageBoss(2));
        addAction(grid, "Kill Boss Leviathan", COLOR_WARN, () -> game.debugDamageBoss(999));
        addAction(grid, "Kill All Normal Enemies", COLOR_WARN, game::debugKillNormalEnemies);
        addAction(grid, "Toggle All Gates", COLOR_ACTION, game::debugToggleGates);
        addAction(grid, "Teleport P1 ke Exit", COLOR_ON, game::debugTeleportToExit);
        addAction(grid, "Force Game Over (LOSE)", COLOR_WARN, game::debugForceLose);

        root.add(grid, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        if (owner != null) {
            setLocation(owner.getX() + owner.getWidth() + 8, owner.getY());
        }
    }

    private void addToggle(JPanel container, String name, BooleanSupplier state, Runnable toggleAction) {
        JButton btn = MainMenuView.createPixelButton(formatToggle(name, state.getAsBoolean()), COLOR_OFF);
        btn.addActionListener(e -> {
            toggleAction.run();
            boolean active = state.getAsBoolean();
            btn.setText(formatToggle(name, active));
            if (active) {
                btn.setForeground(new Color(140, 255, 180));
            } else {
                btn.setForeground(Color.WHITE);
            }
            returnFocusToGame();
        });
        container.add(btn);
    }

    private void addAction(JPanel container, String label, Color color, Runnable action) {
        JButton btn = MainMenuView.createPixelButton(label, color);
        btn.addActionListener(e -> {
            action.run();
            returnFocusToGame();
        });
        container.add(btn);
    }

    private String formatToggle(String name, boolean on) {
        if (on) {
            return name + ": ON";
        }
        return name + ": OFF";
    }

    private void returnFocusToGame() {
        if (focusReturn != null) {
            SwingUtilities.invokeLater(focusReturn);
        }
    }
}
