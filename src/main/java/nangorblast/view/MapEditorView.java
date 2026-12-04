package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import nangorblast.editor.MapEditor;
import nangorblast.editor.TileSymbol;

public class MapEditorView extends JFrame {
    public static final int TILE_SIZE = 46;

    private static final Color BG_DARK = new Color(16, 22, 34);
    private static final Color BG_PANEL = new Color(22, 31, 48);
    private static final Color ACCENT_GOLD = new Color(242, 200, 75);
    private static final Color COLOR_ACTIVE = new Color(40, 98, 186);
    private static final Color COLOR_INACTIVE = new Color(54, 64, 84);
    private static final Color STATUS_OK = new Color(110, 245, 160);
    private static final Color STATUS_ERR = new Color(255, 115, 115);

    private final SpriteRegistry sprites;
    private final EditorCanvas canvas;
    private final JLabel statusLabel;
    private final Map<TileSymbol, JButton> paletteButtons = new LinkedHashMap<>();

    private MapEditorController controller;
    private MapEditor currentEditor;
    private TileSymbol activeSymbol = TileSymbol.DESTRUCTIBLE;

    public MapEditorView() {
        this(new SpriteRegistry());
    }

    public MapEditorView(SpriteRegistry sprites) {
        super("Nangor Blast - Map Maker (Blue Resort 14x10)");
        if (sprites != null) {
            this.sprites = sprites;
        } else {
            this.sprites = new SpriteRegistry();
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel topBar = new JPanel(new BorderLayout(0, 10));
        topBar.setOpaque(false);

        JLabel title = new JLabel("MAP MAKER - BLUE RESORT (14x10)", SwingConstants.CENTER);
        title.setForeground(ACCENT_GOLD);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        topBar.add(title, BorderLayout.NORTH);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionBar.setOpaque(false);

        JButton validateBtn = MainMenuView.createPixelButton("Validate", new Color(40, 98, 186));
        validateBtn.addActionListener(e -> {
            if (controller != null) {
                controller.onValidate();
            }
        });
        JButton saveBtn = MainMenuView.createPixelButton("Save Map", new Color(34, 130, 108));
        saveBtn.addActionListener(e -> {
            if (controller != null) {
                controller.onSave();
            }
        });
        JButton loadBtn = MainMenuView.createPixelButton("Load Map", new Color(160, 110, 26));
        loadBtn.addActionListener(e -> {
            if (controller != null) {
                controller.onLoad();
            }
        });
        JButton resetBtn = MainMenuView.createPixelButton("Reset", new Color(175, 42, 54));
        resetBtn.addActionListener(e -> {
            if (controller != null) {
                controller.onReset();
            }
        });
        JButton closeBtn = MainMenuView.createPixelButton("Tutup", new Color(54, 64, 84));
        closeBtn.addActionListener(e -> dispose());

        actionBar.add(validateBtn);
        actionBar.add(saveBtn);
        actionBar.add(loadBtn);
        actionBar.add(resetBtn);
        actionBar.add(closeBtn);
        topBar.add(actionBar, BorderLayout.SOUTH);
        root.add(topBar, BorderLayout.NORTH);

        canvas = new EditorCanvas();
        JPanel canvasWrapper = new JPanel(new BorderLayout());
        canvasWrapper.setBackground(BG_PANEL);
        canvasWrapper.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 2));
        canvasWrapper.add(canvas, BorderLayout.CENTER);
        root.add(canvasWrapper, BorderLayout.CENTER);

        JPanel palettePanel = new JPanel(new GridLayout(0, 1, 0, 5));
        palettePanel.setBackground(BG_PANEL);
        palettePanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(62, 84, 120), 2), BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JLabel paletteTitle = new JLabel("PALET TILE", SwingConstants.CENTER);
        paletteTitle.setForeground(ACCENT_GOLD);
        paletteTitle.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        palettePanel.add(paletteTitle);

        for (TileSymbol sym : TileSymbol.values()) {
            JButton btn = MainMenuView.createPixelButton(formatSymbolLabel(sym), COLOR_INACTIVE);
            btn.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 9, 12));
            btn.addActionListener(e -> {
                if (controller != null) {
                    controller.onSymbolSelected(sym);
                } else {
                    setSelectedSymbol(sym);
                }
            });
            paletteButtons.put(sym, btn);
            palettePanel.add(btn);
        }
        root.add(palettePanel, BorderLayout.EAST);

        statusLabel = new JLabel("Klik / drag pada grid 14x10 untuk melukis tile Blue Resort.", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(180, 198, 220));
        statusLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
        root.add(statusLabel, BorderLayout.SOUTH);

        setContentPane(root);
        refreshPaletteHighlight();
        pack();
        setLocationRelativeTo(null);
    }

    public void setController(MapEditorController controller) {
        this.controller = controller;
    }

    public void setSelectedSymbol(TileSymbol symbol) {
        if (symbol != null) {
            this.activeSymbol = symbol;
            refreshPaletteHighlight();
        }
    }

    public void render(MapEditor editor, TileSymbol selected) {
        this.currentEditor = editor;
        if (selected != null) {
            this.activeSymbol = selected;
        }
        refreshPaletteHighlight();
        canvas.repaint();
    }

    public void showStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        if (isError) {
            statusLabel.setForeground(STATUS_ERR);
        } else {
            statusLabel.setForeground(STATUS_OK);
        }
    }

    private void refreshPaletteHighlight() {
        for (Map.Entry<TileSymbol, JButton> entry : paletteButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey() == activeSymbol) {
                btn.setForeground(ACCENT_GOLD);
                btn.setText("> " + formatSymbolLabel(entry.getKey()));
            } else {
                btn.setForeground(Color.WHITE);
                btn.setText("  " + formatSymbolLabel(entry.getKey()));
            }
        }
    }

    private String formatSymbolLabel(TileSymbol sym) {
        if (sym == TileSymbol.INDESTRUCTIBLE) {
            return "# Tembok";
        }
        if (sym == TileSymbol.DESTRUCTIBLE) {
            return "D Brick";
        }
        if (sym == TileSymbol.FLOOR) {
            return ". Lantai";
        }
        if (sym == TileSymbol.PLAYER_SPAWN) {
            return "P Player 1";
        }
        if (sym == TileSymbol.PLAYER2_SPAWN) {
            return "2 Player 2";
        }
        if (sym == TileSymbol.ENEMY_SPAWN) {
            return "E Musuh";
        }
        if (sym == TileSymbol.BOSS_SPAWN) {
            return "B Boss";
        }
        if (sym == TileSymbol.EXIT) {
            return "X Exit";
        }
        if (sym == TileSymbol.WATER) {
            return "W Water";
        }
        if (sym == TileSymbol.SWITCH) {
            return "S Switch";
        }
        if (sym == TileSymbol.GATE_CLOSED) {
            return "G Gate Tutup";
        }
        return "g Gate Buka";
    }

    private class EditorCanvas extends JPanel {
        EditorCanvas() {
            setPreferredSize(new Dimension(MapEditor.WIDTH * TILE_SIZE, MapEditor.HEIGHT * TILE_SIZE));
            setBackground(BG_DARK);

            MouseAdapter paintHandler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    applyAt(e.getX(), e.getY());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    applyAt(e.getX(), e.getY());
                }
            };
            addMouseListener(paintHandler);
            addMouseMotionListener(paintHandler);
        }

        private void applyAt(int mx, int my) {
            if (controller == null) {
                return;
            }
            int x = mx / TILE_SIZE;
            int y = my / TILE_SIZE;
            if (x >= 0 && x < MapEditor.WIDTH && y >= 0 && y < MapEditor.HEIGHT) {
                controller.onCellClicked(x, y);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (currentEditor == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            for (int y = 0; y < currentEditor.getHeight(); y++) {
                for (int x = 0; x < currentEditor.getWidth(); x++) {
                    int px = x * TILE_SIZE;
                    int py = y * TILE_SIZE;
                    TileSymbol sym = currentEditor.getCell(x, y);

                    g2.drawImage(sprites.get("tile_floor"), px, py, TILE_SIZE, TILE_SIZE, this);
                    String overlayKey = resolveOverlaySprite(sym);
                    if (overlayKey != null) {
                        Image img = sprites.get(overlayKey);
                        g2.drawImage(img, px, py, TILE_SIZE, TILE_SIZE, this);
                    }

                    g2.setColor(new Color(255, 255, 255, 28));
                    g2.drawRect(px, py, TILE_SIZE - 1, TILE_SIZE - 1);
                }
            }
        }

        private String resolveOverlaySprite(TileSymbol sym) {
            if (sym == TileSymbol.INDESTRUCTIBLE) {
                return "block_indestructible";
            }
            if (sym == TileSymbol.DESTRUCTIBLE) {
                return "block_destructible";
            }
            if (sym == TileSymbol.PLAYER_SPAWN) {
                return "player_1_down";
            }
            if (sym == TileSymbol.PLAYER2_SPAWN) {
                return "player_2_down";
            }
            if (sym == TileSymbol.ENEMY_SPAWN) {
                return "enemy_patrol";
            }
            if (sym == TileSymbol.BOSS_SPAWN) {
                return "boss_leviathan";
            }
            if (sym == TileSymbol.EXIT) {
                return "tile_exit";
            }
            if (sym == TileSymbol.WATER) {
                return "tile_water";
            }
            if (sym == TileSymbol.SWITCH) {
                return "tile_switch";
            }
            if (sym == TileSymbol.GATE_CLOSED) {
                return "tile_gate_closed";
            }
            if (sym == TileSymbol.GATE_OPEN) {
                return "tile_gate_open";
            }
            return null;
        }
    }
}
