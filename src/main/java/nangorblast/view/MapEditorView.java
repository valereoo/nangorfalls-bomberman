package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class MapEditorView extends JFrame {
    public static final int GRID_WIDTH = 14;
    public static final int GRID_HEIGHT = 10;
    public static final int TILE_SIZE = 44;

    private final char[][] grid = new char[GRID_HEIGHT][GRID_WIDTH];
    private final JComboBox<String> paletteCombo;
    private final JButton validateButton;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JButton resetButton;
    private final JLabel statusLabel;
    private final JTextArea previewArea;
    private final EditorCanvas canvas;
    private MapEditorController controller;

    public MapEditorView() {
        super("Nangor Blast - Map Maker (14x10)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        initDefaultGrid();

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        topBar.setBorder(new EmptyBorder(6, 8, 0, 8));

        topBar.add(new JLabel("Tile:"));
        paletteCombo = new JComboBox<>(new String[]{
                ". - Walkable Space",
                "# - Indestructible Block",
                "D - Destructible Block",
                "R - Reinforced Block",
                "P - Player Spawn",
                "E - Normal Enemy Spawn",
                "B - Boss Spawn",
                "X - Exit",
                "W - Water Tile",
                "I - Ice Tile",
                "H - Lava Tile",
                "L - Laser Trap",
                "S - Switch",
                "G - Gate CLOSED",
                "g - Gate OPEN",
                "+ - Bomb Up",
                "f - Fire Up",
                "s - Speed Up",
                "r - Remote Detonator",
                "h - Heart"
        });
        topBar.add(paletteCombo);

        validateButton = new JButton("Validate");
        saveButton = new JButton("Save Map");
        loadButton = new JButton("Load Map");
        resetButton = new JButton("Reset Border");

        topBar.add(validateButton);
        topBar.add(saveButton);
        topBar.add(loadButton);
        topBar.add(resetButton);

        add(topBar, BorderLayout.NORTH);

        canvas = new EditorCanvas();
        add(canvas, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(4, 4));
        bottomPanel.setBorder(new EmptyBorder(0, 8, 8, 8));

        statusLabel = new JLabel("Siap mengedit map 14x10 (butuh tepat 1 P, 5 E, 1 B, 1 X).");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        previewArea = new JTextArea(6, 50);
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        bottomPanel.add(new JScrollPane(previewArea), BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        wireDefaultActions();
        refreshPreview();
        pack();
        setLocationRelativeTo(null);
    }

    public void setController(MapEditorController controller) {
        this.controller = controller;
        if (this.controller != null) {
            this.controller.onViewReady(this);
        }
    }

    private void wireDefaultActions() {
        validateButton.addActionListener(e -> {
            if (controller != null) {
                controller.handleValidate();
            } else {
                setStatusMessage("Controller belum terpasang.", false);
            }
        });

        saveButton.addActionListener(e -> {
            if (controller != null) {
                controller.handleSave();
            }
        });

        loadButton.addActionListener(e -> {
            if (controller != null) {
                controller.handleLoad();
            }
        });

        resetButton.addActionListener(e -> {
            if (controller != null) {
                controller.handleReset();
            } else {
                initDefaultGrid();
                refreshPreview();
            }
        });
    }

    public void initDefaultGrid() {
        for (int y = 0; y < GRID_HEIGHT; y++) {
            for (int x = 0; x < GRID_WIDTH; x++) {
                boolean border = (y == 0 || y == GRID_HEIGHT - 1 || x == 0 || x == GRID_WIDTH - 1);
                grid[y][x] = border ? '#' : '.';
            }
        }
    }

    public char getSelectedSymbol() {
        Object item = paletteCombo.getSelectedItem();
        if (item == null || item.toString().isEmpty()) {
            return '.';
        }
        return item.toString().charAt(0);
    }

    public char[][] getGridCopy() {
        char[][] copy = new char[GRID_HEIGHT][GRID_WIDTH];
        for (int y = 0; y < GRID_HEIGHT; y++) {
            System.arraycopy(grid[y], 0, copy[y], 0, GRID_WIDTH);
        }
        return copy;
    }

    public void setGrid(char[][] newGrid) {
        initDefaultGrid();
        if (newGrid != null) {
            int rows = Math.min(GRID_HEIGHT, newGrid.length);
            for (int y = 0; y < rows; y++) {
                if (newGrid[y] == null) {
                    continue;
                }
                int cols = Math.min(GRID_WIDTH, newGrid[y].length);
                for (int x = 0; x < cols; x++) {
                    grid[y][x] = newGrid[y][x];
                }
            }
        }
        refreshPreview();
    }

    public void setTileAt(int x, int y, char symbol) {
        if (x < 0 || x >= GRID_WIDTH || y < 0 || y >= GRID_HEIGHT) {
            return;
        }
        grid[y][x] = symbol;
        refreshPreview();
    }

    public void setStatusMessage(String message, boolean valid) {
        statusLabel.setText(message);
        statusLabel.setForeground(valid ? new Color(22, 163, 74) : new Color(220, 38, 38));
    }

    public void refreshPreview() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < GRID_HEIGHT; y++) {
            for (int x = 0; x < GRID_WIDTH; x++) {
                sb.append(grid[y][x]);
                if (x < GRID_WIDTH - 1) {
                    sb.append(' ');
                }
            }
            if (y < GRID_HEIGHT - 1) {
                sb.append('\n');
            }
        }
        previewArea.setText(sb.toString());
        canvas.repaint();
    }

    public File promptSaveFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Map Nangor Blast");
        int result = chooser.showSaveDialog(this);
        return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    public File promptLoadFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Muat Map Nangor Blast");
        int result = chooser.showOpenDialog(this);
        return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    private final class EditorCanvas extends JPanel {
        EditorCanvas() {
            setPreferredSize(new Dimension(GRID_WIDTH * TILE_SIZE, GRID_HEIGHT * TILE_SIZE));
            setBackground(new Color(241, 245, 249));

            MouseAdapter adapter = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    paintAtMouse(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    paintAtMouse(e);
                }
            };
            addMouseListener(adapter);
            addMouseMotionListener(adapter);
        }

        private void paintAtMouse(MouseEvent e) {
            int gx = e.getX() / TILE_SIZE;
            int gy = e.getY() / TILE_SIZE;
            if (gx < 0 || gx >= GRID_WIDTH || gy < 0 || gy >= GRID_HEIGHT) {
                return;
            }
            if (controller != null) {
                controller.handleTileClick(gx, gy, getSelectedSymbol());
            } else {
                setTileAt(gx, gy, getSelectedSymbol());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!(g instanceof Graphics2D g2)) {
                return;
            }
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font("Monospaced", Font.BOLD, 14));

            for (int y = 0; y < GRID_HEIGHT; y++) {
                for (int x = 0; x < GRID_WIDTH; x++) {
                    int px = x * TILE_SIZE;
                    int py = y * TILE_SIZE;
                    char sym = grid[y][x];

                    g2.setColor(colorForSymbol(sym));
                    g2.fillRect(px, py, TILE_SIZE, TILE_SIZE);

                    g2.setColor(new Color(148, 163, 184));
                    g2.drawRect(px, py, TILE_SIZE, TILE_SIZE);

                    g2.setColor(sym == '#' || sym == 'R' ? Color.WHITE : Color.BLACK);
                    g2.drawString(String.valueOf(sym), px + TILE_SIZE / 2 - 4, py + TILE_SIZE / 2 + 5);
                }
            }
        }

        private Color colorForSymbol(char sym) {
            return switch (sym) {
                case '#' -> new Color(30, 41, 59);
                case 'D' -> new Color(217, 119, 6);
                case 'R' -> new Color(71, 85, 105);
                case 'P' -> new Color(34, 197, 94);
                case 'E' -> new Color(168, 85, 247);
                case 'B' -> new Color(220, 38, 38);
                case 'X' -> new Color(250, 204, 21);
                case 'W' -> new Color(56, 189, 248);
                case 'I' -> new Color(186, 230, 253);
                case 'H' -> new Color(251, 146, 60);
                case 'L' -> new Color(244, 63, 94);
                case 'S' -> new Color(52, 211, 153);
                case 'G', 'g' -> new Color(148, 163, 184);
                case '+', 'f', 's', 'r', 'h' -> new Color(254, 240, 138);
                default -> new Color(248, 250, 252);
            };
        }
    }
}