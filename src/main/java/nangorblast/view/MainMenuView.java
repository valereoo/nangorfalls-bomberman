package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nangorblast.engine.GameMode;

// Layar menu utama Nangor Blast (Single Player, Co-op, Custom Map, Map Maker, How to Play, Exit)
// Bagian : Valereo
public class MainMenuView extends JPanel {
    private static final Color BG_COLOR = new Color(16, 22, 34);
    private static final Color TITLE_COLOR = new Color(242, 200, 75);
    private static final Color STATUS_COLOR = new Color(180, 198, 220);

    private Consumer<GameMode> onStartGame;
    private Runnable onChooseCustomMap;
    private Runnable onMapMaker;
    private Runnable onHowToPlay;
    private Runnable onExit;

    private final Image backgroundImg;
    private final JLabel statusLabel;
    private final JButton singleButton;
    private final JButton coopButton;
    private final JButton customMapButton;
    private final JButton mapMakerButton;
    private final JButton howToPlayButton;
    private final JButton exitButton;

    public MainMenuView(SpriteRegistry sprites) {
        setLayout(new BorderLayout(16, 16));
        setBackground(BG_COLOR);

        // Muat gambar background pixel-art menu utama jika tersedia
        if (sprites != null) {
            backgroundImg = sprites.get("menu_bg");
        } else {
            backgroundImg = null;
        }

        // Bagian atas: tampilkan logo dari SpriteRegistry kalau ada, kalau belum ada pakai teks judul
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        Image logoImg = null;
        if (sprites != null) {
            logoImg = sprites.get("title_logo");
        }
        if (logoImg != null) {
            Image scaled = logoImg.getScaledInstance(480, 168, Image.SCALE_FAST);
            JLabel logoLabel = new JLabel(new ImageIcon(scaled), SwingConstants.CENTER);
            header.add(logoLabel, BorderLayout.CENTER);
        } else {
            JLabel title = new JLabel("NANGOR BLAST - BLUE RESORT", SwingConstants.CENTER);
            title.setForeground(TITLE_COLOR);
            title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
            header.add(title, BorderLayout.CENTER);
        }
        add(header, BorderLayout.NORTH);

        // Bagian tengah: susun 6 tombol menu secara vertikal di tengah layar
        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.ipadx = 80;

        singleButton = addMenuButton(buttons, gbc, 0, "Start Game - Single Player", new Color(40, 98, 186), () -> {
            if (onStartGame != null) {
                onStartGame.accept(GameMode.SINGLE);
            }
        });
        coopButton = addMenuButton(buttons, gbc, 1, "Start Game - Local Co-op 2P", new Color(175, 42, 54), () -> {
            if (onStartGame != null) {
                onStartGame.accept(GameMode.COOP);
            }
        });
        customMapButton = addMenuButton(buttons, gbc, 2, "Load Custom Map & Play", new Color(34, 130, 108), () -> {
            if (onChooseCustomMap != null) {
                onChooseCustomMap.run();
            }
        });
        mapMakerButton = addMenuButton(buttons, gbc, 3, "Map Maker - Blue Resort", new Color(160, 110, 26), () -> {
            if (onMapMaker != null) {
                onMapMaker.run();
            }
        });
        howToPlayButton = addMenuButton(buttons, gbc, 4, "How to Play", new Color(68, 76, 94), () -> {
            if (onHowToPlay != null) {
                onHowToPlay.run();
            }
        });
        exitButton = addMenuButton(buttons, gbc, 5, "Exit", new Color(50, 54, 66), () -> {
            if (onExit != null) {
                onExit.run();
            }
        });
        add(buttons, BorderLayout.CENTER);

        // Bagian bawah: teks info singkat
        statusLabel = new JLabel("Blue Resort - Boss Leviathan", SwingConstants.CENTER);
        statusLabel.setForeground(STATUS_COLOR);
        statusLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(statusLabel, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImg != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int panelW = getWidth();
            int panelH = getHeight();
            int imgW = backgroundImg.getWidth(this);
            int imgH = backgroundImg.getHeight(this);
            if (imgW > 0 && imgH > 0) {
                double scaleX = (double) panelW / imgW;
                double scaleY = (double) panelH / imgH;
                double scale = Math.max(scaleX, scaleY);
                int drawW = (int) Math.ceil(imgW * scale);
                int drawH = (int) Math.ceil(imgH * scale);
                int drawX = (panelW - drawW) / 2;
                int drawY = (panelH - drawH) / 2;
                g2.drawImage(backgroundImg, drawX, drawY, drawW, drawH, this);
            } else {
                g2.drawImage(backgroundImg, 0, 0, panelW, panelH, this);
            }
            // Lapisan gelap tipis biar logo dan tombol tetap kontras dan gampang dibaca
            g2.setColor(new Color(10, 16, 28, 65));
            g2.fillRect(0, 0, panelW, panelH);
            g2.dispose();
        }
    }

    // Helper biar pembuatan tombol seragam dan nggak berulang-ulang
    private JButton addMenuButton(JPanel container, GridBagConstraints gbc, int row, String text, Color bg, Runnable action) {
        JButton btn = createPixelButton(text, bg);
        btn.addActionListener(e -> action.run());
        gbc.gridy = row;
        container.add(btn, gbc);
        return btn;
    }

    // Tombol retro pixel-art 3D dengan outline hitam, 3D bawahnya, dan efek hover/pressed
    static JButton createPixelButton(String text, Color baseColor) {
        return new JButton(text) {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setForeground(Color.WHITE);
                setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createEmptyBorder(12, 26, 16, 26));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

                int p = 3;
                int w = getWidth();
                int h = getHeight();
                boolean pressed = getModel().isPressed();
                int pressOffset = 0;
                if (pressed) {
                    pressOffset = p;
                }

                Color faceColor = baseColor;
                if (pressed) {
                    faceColor = shiftColor(baseColor, -12);
                } else if (hovered) {
                    faceColor = shiftColor(baseColor, 26);
                }
                Color highlightColor = shiftColor(faceColor, 65);
                Color lowerFaceShade = shiftColor(faceColor, -24);
                Color lipColor = shiftColor(baseColor, -52);
                Color lipDark = shiftColor(baseColor, -78);
                Color outlineColor = new Color(14, 18, 28);

                int topY = pressOffset;
                int bodyH = h - topY;
                int lipH = 2 * p;
                if (pressed) {
                    lipH = p;
                }
                int faceBottom = h - p - lipH;

                // Isi 3D bagian bawah
                g2.setColor(lipColor);
                g2.fillRect(p, faceBottom, w - 2 * p, lipH);
                g2.setColor(lipDark);
                g2.fillRect(2 * p, h - 2 * p, w - 4 * p, p);

                // Isi tombol bagian atas
                g2.setColor(faceColor);
                g2.fillRect(p, topY + p, w - 2 * p, faceBottom - (topY + p));

                // Highlight terang di sisi atas tombol
                g2.setColor(highlightColor);
                g2.fillRect(2 * p, topY + p, w - 4 * p, p);
                g2.fillRect(p, topY + 2 * p, p, p);
                g2.fillRect(w - 2 * p, topY + 2 * p, p, p);

                // Garis bevel tipis pemisah tombol dan bayangan 3D
                g2.setColor(lowerFaceShade);
                g2.fillRect(p, faceBottom - p, w - 2 * p, p);

                // Outline hitam (sudut pixel)
                g2.setColor(outlineColor);
                g2.fillRect(2 * p, topY, w - 4 * p, p);
                g2.fillRect(p, topY + p, p, p);
                g2.fillRect(w - 2 * p, topY + p, p, p);
                g2.fillRect(0, topY + 2 * p, p, bodyH - 4 * p);
                g2.fillRect(w - p, topY + 2 * p, p, bodyH - 4 * p);
                g2.fillRect(p, h - 2 * p, p, p);
                g2.fillRect(w - 2 * p, h - 2 * p, p, p);
                g2.fillRect(2 * p, h - p, w - 4 * p, p);

                // Gambar teks di tengah tombol (ikut turun saat ditekan) + drop shadow pixel
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String label = getText();
                int textX = (w - fm.stringWidth(label)) / 2;
                int faceCenterY = (topY + p + faceBottom) / 2;
                int textY = faceCenterY + (fm.getAscent() - fm.getDescent()) / 2;

                g2.setColor(new Color(0, 0, 0, 140));
                g2.drawString(label, textX + 2, textY + 2);
                g2.setColor(getForeground());
                g2.drawString(label, textX, textY);

                g2.dispose();
            }
        };
    }

    private static Color shiftColor(Color c, int delta) {
        int r = clampChannel(c.getRed() + delta);
        int g = clampChannel(c.getGreen() + delta);
        int b = clampChannel(c.getBlue() + delta);
        return new Color(r, g, b);
    }

    private static int clampChannel(int val) {
        if (val < 0) {
            return 0;
        }
        if (val > 255) {
            return 255;
        }
        return val;
    }

    public void setOnStartGame(Consumer<GameMode> onStartGame) {
        this.onStartGame = onStartGame;
    }

    public void setOnChooseCustomMap(Runnable onChooseCustomMap) {
        this.onChooseCustomMap = onChooseCustomMap;
    }

    public void setOnMapMaker(Runnable onMapMaker) {
        this.onMapMaker = onMapMaker;
    }

    public void setOnHowToPlay(Runnable onHowToPlay) {
        this.onHowToPlay = onHowToPlay;
    }

    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    // Update teks status di footer dan tampilkan popup info ke pemain
    public void showMessage(String msg) {
        statusLabel.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Nangor Blast", JOptionPane.INFORMATION_MESSAGE);
    }

    public void setStatusText(String msg) {
        statusLabel.setText(msg);
    }

    public String getStatusText() {
        return statusLabel.getText();
    }

    public JButton getSingleButton() {
        return singleButton;
    }

    public JButton getCoopButton() {
        return coopButton;
    }

    public JButton getCustomMapButton() {
        return customMapButton;
    }

    public JButton getMapMakerButton() {
        return mapMakerButton;
    }

    public JButton getHowToPlayButton() {
        return howToPlayButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }
}
