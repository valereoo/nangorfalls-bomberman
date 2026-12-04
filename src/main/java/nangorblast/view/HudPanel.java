package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nangorblast.engine.Game;
import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.Player;

// Panel HUD 2 baris buat menampilkan nyawa, skor, timer, tipe bomb, power-up, dan status Boss
// Bagian : Valereo
public class HudPanel extends JPanel {
    private final JLabel p1MainLabel;
    private final JLabel p1SubLabel;
    private final JLabel centerLabel;
    private final JLabel p2MainLabel;
    private final JLabel p2SubLabel;
    private final JLabel bossLabel;

    public HudPanel() {
        setLayout(new BorderLayout(12, 4));
        setBackground(new Color(18, 24, 36));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(217, 161, 38)), BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        setPreferredSize(new Dimension(760, 72));

        // Kiri: info Player 1 dalam 2 baris biar nggak kepotong saat power-up penuh
        JPanel p1Box = new JPanel(new GridLayout(2, 1, 0, 2));
        p1Box.setOpaque(false);
        p1MainLabel = new JLabel("P1 ♥♥♥ | NORMAL", SwingConstants.LEFT);
        p1MainLabel.setForeground(new Color(130, 196, 255));
        p1MainLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        p1SubLabel = new JLabel("B:1 R:1", SwingConstants.LEFT);
        p1SubLabel.setForeground(new Color(180, 212, 245));
        p1SubLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        p1Box.add(p1MainLabel);
        p1Box.add(p1SubLabel);

        // Tengah: Score, Timer, dan status Boss Leviathan
        JPanel centerBox = new JPanel(new GridLayout(2, 1, 0, 2));
        centerBox.setOpaque(false);
        centerLabel = new JLabel("SCORE: 0 | TIME: 300s", SwingConstants.CENTER);
        centerLabel.setForeground(new Color(242, 200, 75));
        centerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        bossLabel = new JLabel("LEVIATHAN HP: 8/8 (P1)", SwingConstants.CENTER);
        bossLabel.setForeground(new Color(108, 242, 190));
        bossLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        centerBox.add(centerLabel);
        centerBox.add(bossLabel);

        // Kanan: info Player 2 (Co-op) atau petunjuk pause (Single)
        JPanel p2Box = new JPanel(new GridLayout(2, 1, 0, 2));
        p2Box.setOpaque(false);
        p2MainLabel = new JLabel("[Esc / P: Pause]", SwingConstants.RIGHT);
        p2MainLabel.setForeground(new Color(255, 140, 150));
        p2MainLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        p2SubLabel = new JLabel("", SwingConstants.RIGHT);
        p2SubLabel.setForeground(new Color(240, 185, 190));
        p2SubLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        p2Box.add(p2MainLabel);
        p2Box.add(p2SubLabel);

        add(p1Box, BorderLayout.WEST);
        add(centerBox, BorderLayout.CENTER);
        add(p2Box, BorderLayout.EAST);
    }

    public void update(Game game) {
        if (game == null) {
            return;
        }
        centerLabel.setText(String.format("SCORE: %d | TIME: %ds", game.getScore(), game.getTimer()));
        List<Player> players = game.getPlayers();
        if (!players.isEmpty()) {
            Player p1 = players.get(0);
            p1MainLabel.setText(formatMain("P1", p1, game));
            p1SubLabel.setText(formatSub(p1));
            if (players.size() > 1) {
                Player p2 = players.get(1);
                p2MainLabel.setText(formatMain("P2", p2, game));
                p2SubLabel.setText(formatSub(p2));
            } else {
                p2MainLabel.setText("[Esc / P: Pause]");
                p2SubLabel.setText("Blue Resort");
            }
        }

        BossEnemy boss = game.findBoss();
        if (boss != null && boss.isAlive()) {
            String status = "";
            if (game.isBossVulnerable()) {
                status = " [RENTAN!]";
            }
            int phase = game.getBossPhase(boss);
            bossLabel.setText(String.format("LEVIATHAN HP: %d/%d (P%d)%s", boss.getHealth(), boss.getMaxHealth(), phase, status));
            if (game.isBossVulnerable()) {
                bossLabel.setForeground(new Color(255, 215, 70));
            } else {
                bossLabel.setForeground(new Color(108, 242, 190));
            }
        } else {
            bossLabel.setText("LEVIATHAN KALAH! MASUK PORTAL EXIT!");
            bossLabel.setForeground(new Color(110, 245, 160));
        }
    }

    private String formatMain(String tag, Player p, Game game) {
        String hearts = "♥".repeat(Math.max(0, p.getLives()));
        if (hearts.isEmpty()) {
            hearts = "DEAD";
        }
        String bombName = game.getSelectedBombType(p).name();
        return String.format("%s %s | %s", tag, hearts, bombName);
    }

    private String formatSub(Player p) {
        StringBuilder sb = new StringBuilder();
        sb.append("B:").append(p.getBombCapacity()).append(" R:").append(p.getBlastRange());
        if (p.isRemoteUnlocked()) {
            sb.append(" [REM]");
        }
        if (p.getKickQuota() > 0) {
            sb.append(" [KICK:").append(p.getKickQuota()).append("]");
        }
        return sb.toString();
    }
}
