package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

// Layar panduan bermain, mekanik Blue Resort, dan daftar kontrol P1 & P2
// Bagian : Valereo
public class HowToPlayView extends JPanel {
    private static final Color BG_COLOR = new Color(16, 22, 34);
    private static final Color PANEL_COLOR = new Color(24, 34, 50);
    private static final Color TITLE_COLOR = new Color(242, 200, 75);
    private static final Color TEXT_COLOR = new Color(230, 238, 248);

    private Runnable onBack;
    private final JButton backButton;

    public HowToPlayView() {
        this(null);
    }

    public HowToPlayView(Runnable onBack) {
        this.onBack = onBack;
        setLayout(new BorderLayout(12, 12));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel title = new JLabel("HOW TO PLAY - NANGOR BLAST", SwingConstants.CENTER);
        title.setForeground(TITLE_COLOR);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        JTextArea guide = new JTextArea(buildGuideText());
        guide.setEditable(false);
        guide.setLineWrap(true);
        guide.setWrapStyleWord(true);
        guide.setBackground(PANEL_COLOR);
        guide.setForeground(TEXT_COLOR);
        guide.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        guide.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        guide.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(guide);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(48, 66, 94)));
        add(scrollPane, BorderLayout.CENTER);

        backButton = MainMenuView.createPixelButton("Kembali ke Main Menu (ESC)", new Color(40, 98, 186));
        backButton.addActionListener(e -> triggerBack());
        add(backButton, BorderLayout.SOUTH);

        // Biar tombol ESC juga langsung balik ke menu utama
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back");
        getActionMap().put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                triggerBack();
            }
        });
    }

    private String buildGuideText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TUJUAN PERMAINAN ===\n");
        sb.append("- Kalahkan seluruh musuh dan Boss Leviathan di arena Blue Resort.\n");
        sb.append("- Setelah seluruh musuh kalah, masuk ke Portal Exit untuk menang.\n\n");
        sb.append("=== KONTROL PLAYER 1 ===\n");
        sb.append("  W / A / S / D   : Gerak Atas / Kiri / Bawah / Kanan\n");
        sb.append("  SPACE / B       : Pasang Bom\n");
        sb.append("  1 / 2 / 3       : Pilih Bom (Normal / Pumped / Remote)\n");
        sb.append("  Q               : Ledakkan Remote Bomb\n");
        sb.append("  K               : Tendang Bom (Bomb Kick B02)\n");
        sb.append("  ESC / P         : Pause Game\n\n");
        sb.append("=== KONTROL PLAYER 2 (MODE CO-OP) ===\n");
        sb.append("  Arrow Keys      : Gerak Atas / Kiri / Bawah / Kanan\n");
        sb.append("  ENTER           : Pasang Bom\n");
        sb.append("  [ / ] / \\       : Pilih Bom (Normal / Pumped / Remote)\n");
        sb.append("  RIGHT SHIFT     : Ledakkan Remote Bomb\n");
        sb.append("  SLASH (/)       : Tendang Bom (Bomb Kick B02)\n\n");
        sb.append("=== MEKANIK BLUE RESORT ===\n");
        sb.append("- Water Tile      : Memperlambat kecepatan gerak sebesar 50%.\n");
        sb.append("- Switch & Gate   : Injak Switch untuk membuka/menutup semua Gate.\n");
        sb.append("- Pumped Bomb     : Ledakan +2 (maks 7) dan beri 2 damage ke Boss.\n");
        sb.append("- Boss Leviathan  : Rentan 4 detik setelah serangan TailSplash / Tsunami.\n");
        sb.append("- Bomb Kick       : Tendang bom ke arah hadap jika punya kuota Kick.\n");
        return sb.toString();
    }

    private void triggerBack() {
        if (onBack != null) {
            onBack.run();
        }
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
