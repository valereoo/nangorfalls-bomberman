package nangorblast.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import javax.swing.JPanel;
import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.block.ReinforcedBlock;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.Explosion;
import nangorblast.model.common.Position;
import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.Enemy;
import nangorblast.model.entity.Player;
import nangorblast.model.powerup.PowerUp;

public class GameView extends JPanel {
    public static final int DEFAULT_GRID_WIDTH = 14;
    public static final int DEFAULT_GRID_HEIGHT = 10;
    public static final int DEFAULT_TILE_SIZE = 48;
    public static final int HUD_HEIGHT = 46;

    private int tileSize = DEFAULT_TILE_SIZE;
    private int gridWidth = DEFAULT_GRID_WIDTH;
    private int gridHeight = DEFAULT_GRID_HEIGHT;

    private Block[][] blockGrid;
    private char[][] symbolGrid;
    private Collection<Position> waterTiles = Collections.emptyList();
    private Collection<Position> iceTiles = Collections.emptyList();
    private Collection<Position> lavaTiles = Collections.emptyList();
    private Collection<Position> laserTiles = Collections.emptyList();
    private Collection<Position> switchTiles = Collections.emptyList();
    private Collection<Position> closedGateTiles = Collections.emptyList();
    private Collection<Position> openGateTiles = Collections.emptyList();
    private Position exitPosition;

    private Player player;
    private Collection<? extends Enemy> enemies = Collections.emptyList();
    private BossEnemy boss;
    private Collection<? extends Bomb> bombs = Collections.emptyList();
    private Collection<? extends Explosion> explosions = Collections.emptyList();
    private Collection<? extends PowerUp> powerUps = Collections.emptyList();
    private Collection<Position> warningTiles = Collections.emptyList();
    private Collection<Position> activeAttackTiles = Collections.emptyList();

    private String selectedBombType = "NORMAL";
    private String gameState = "PLAYING";
    private int score = 0;
    private int timerSeconds = 300;
    private String statusMessage = "";
    private SpriteRegistry spriteRegistry;

    public GameView() {
        setBackground(new Color(15, 23, 42));
        setPreferredSize(new Dimension(gridWidth * tileSize, gridHeight * tileSize + HUD_HEIGHT));
    }

    public GameView(SpriteRegistry spriteRegistry) {
        this();
        this.spriteRegistry = spriteRegistry;
    }

    public void setSpriteRegistry(SpriteRegistry spriteRegistry) {
        this.spriteRegistry = spriteRegistry;
        repaint();
    }

    public void setTileSize(int tileSize) {
        this.tileSize = Math.max(20, tileSize);
        updatePreferredSize();
    }

    public int getTileSize() {
        return tileSize;
    }

    public void setGridDimensions(int width, int height) {
        this.gridWidth = Math.max(1, width);
        this.gridHeight = Math.max(1, height);
        updatePreferredSize();
    }

    private void updatePreferredSize() {
        setPreferredSize(new Dimension(gridWidth * tileSize, gridHeight * tileSize + HUD_HEIGHT));
        revalidate();
    }

    public void setSymbolGrid(char[][] symbolGrid) {
        this.symbolGrid = symbolGrid;
        if (symbolGrid != null && symbolGrid.length > 0 && symbolGrid[0] != null) {
            this.gridHeight = symbolGrid.length;
            this.gridWidth = symbolGrid[0].length;
            updatePreferredSize();
        }
        repaint();
    }

    public void setEnvironmentState(
            Collection<Position> waterTiles,
            Collection<Position> iceTiles,
            Collection<Position> lavaTiles,
            Collection<Position> laserTiles,
            Collection<Position> switchTiles,
            Collection<Position> closedGateTiles,
            Collection<Position> openGateTiles,
            Position exitPosition) {
        this.waterTiles = waterTiles == null ? Collections.emptyList() : waterTiles;
        this.iceTiles = iceTiles == null ? Collections.emptyList() : iceTiles;
        this.lavaTiles = lavaTiles == null ? Collections.emptyList() : lavaTiles;
        this.laserTiles = laserTiles == null ? Collections.emptyList() : laserTiles;
        this.switchTiles = switchTiles == null ? Collections.emptyList() : switchTiles;
        this.closedGateTiles = closedGateTiles == null ? Collections.emptyList() : closedGateTiles;
        this.openGateTiles = openGateTiles == null ? Collections.emptyList() : openGateTiles;
        this.exitPosition = exitPosition;
        repaint();
    }

    public void setAttackOverlays(Collection<Position> warningTiles, Collection<Position> activeAttackTiles) {
        this.warningTiles = warningTiles == null ? Collections.emptyList() : warningTiles;
        this.activeAttackTiles = activeAttackTiles == null ? Collections.emptyList() : activeAttackTiles;
        repaint();
    }

    public void renderState(
            Block[][] blockGrid,
            Player player,
            Collection<? extends Enemy> enemies,
            BossEnemy boss,
            Collection<? extends Bomb> bombs,
            Collection<? extends Explosion> explosions,
            Collection<? extends PowerUp> powerUps,
            String selectedBombType,
            int score,
            int timerSeconds,
            String gameState,
            String statusMessage) {
        this.blockGrid = blockGrid;
        this.player = player;
        this.enemies = enemies == null ? Collections.emptyList() : enemies;
        this.boss = boss;
        this.bombs = bombs == null ? Collections.emptyList() : bombs;
        this.explosions = explosions == null ? Collections.emptyList() : explosions;
        this.powerUps = powerUps == null ? Collections.emptyList() : powerUps;
        this.selectedBombType = (selectedBombType == null || selectedBombType.isBlank()) ? "NORMAL" : selectedBombType;
        this.score = score;
        this.timerSeconds = Math.max(0, timerSeconds);
        this.gameState = (gameState == null || gameState.isBlank()) ? "PLAYING" : gameState;
        this.statusMessage = statusMessage == null ? "" : statusMessage;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!(g instanceof Graphics2D g2)) {
            return;
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawHud(g2);

        int offsetY = HUD_HEIGHT;
        drawBaseFloor(g2, offsetY);
        drawSymbolGridIfPresent(g2, offsetY);
        drawSpecialTiles(g2, offsetY);
        drawExitTile(g2, offsetY);
        drawBlocks(g2, offsetY);
        drawPowerUps(g2, offsetY);
        drawBombs(g2, offsetY);
        drawExplosions(g2, offsetY);
        drawDangerOverlays(g2, offsetY);
        drawEnemies(g2, offsetY);
        drawBoss(g2, offsetY);
        drawPlayer(g2, offsetY);
        drawStateBanner(g2, offsetY);
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(new Color(15, 23, 42));
        g2.fillRect(0, 0, getWidth(), HUD_HEIGHT);
        g2.setColor(new Color(56, 189, 248));
        g2.drawLine(0, HUD_HEIGHT - 1, getWidth(), HUD_HEIGHT - 1);

        int lives = player != null ? readInt(player, 0, "getLives") : 0;
        int bombCap = player != null ? readInt(player, 0, "getBombCapacity") : 0;
        int range = player != null ? readInt(player, 0, "getBlastRange") : 0;
        boolean remote = player != null && readBoolean(player, false, "isRemoteUnlocked", "hasRemoteDetonator");

        int mins = timerSeconds / 60;
        int secs = timerSeconds % 60;

        String hud = String.format(
                "Lives: %d | Bombs: %d | Range: %d | Bomb: %s | Remote: %s | Score: %d | Time: %02d:%02d",
                lives,
                bombCap,
                range,
                selectedBombType,
                remote ? "ON" : "OFF",
                score,
                mins,
                secs);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString(hud, 10, 28);

        if (boss != null && isEntityAlive(boss)) {
            int hp = readInt(boss, 0, "getHealth");
            int maxHp = readInt(boss, hp, "getMaxHealth");
            int phase = readInt(boss, 1, "getCurrentPhase");
            boolean vuln = readBoolean(boss, false, "isVulnerable");
            String bossText = String.format("Boss HP: %d/%d (P%d)%s", hp, maxHp, phase, vuln ? " [VULN]" : "");
            g2.setColor(vuln ? new Color(250, 204, 21) : new Color(248, 113, 113));
            g2.drawString(bossText, Math.max(10, getWidth() - 210), 28);
        }
    }

    private void drawBaseFloor(Graphics2D g2, int offsetY) {
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                int px = x * tileSize;
                int py = offsetY + y * tileSize;
                if (!drawSprite(g2, "floor", px, py)) {
                    g2.setColor(((x + y) % 2 == 0) ? new Color(241, 245, 249) : new Color(226, 232, 240));
                    g2.fillRect(px, py, tileSize, tileSize);
                    g2.setColor(new Color(203, 213, 225));
                    g2.drawRect(px, py, tileSize, tileSize);
                }
            }
        }
    }

    private void drawSymbolGridIfPresent(Graphics2D g2, int offsetY) {
        if (symbolGrid == null) {
            return;
        }
        for (int y = 0; y < symbolGrid.length; y++) {
            if (symbolGrid[y] == null) {
                continue;
            }
            for (int x = 0; x < symbolGrid[y].length; x++) {
                char ch = symbolGrid[y][x];
                int px = x * tileSize;
                int py = offsetY + y * tileSize;
                switch (ch) {
                    case 'W' -> drawFilledTile(g2, "water", px, py, new Color(2, 132, 199, 180), "W");
                    case 'I' -> drawFilledTile(g2, "ice", px, py, new Color(125, 211, 252, 180), "I");
                    case 'H' -> drawFilledTile(g2, "lava", px, py, new Color(234, 88, 12, 190), "H");
                    case 'L' -> drawFilledTile(g2, "laser", px, py, new Color(225, 29, 72, 175), "L");
                    case 'S' -> drawFilledTile(g2, "switch", px, py, new Color(16, 185, 129, 185), "S");
                    case 'G' -> drawFilledTile(g2, "gate_closed", px, py, new Color(100, 116, 139, 210), "G");
                    case 'g' -> drawFilledTile(g2, "gate_open", px, py, new Color(134, 239, 172, 150), "g");
                    case 'X' -> drawFilledTile(g2, "exit", px, py, new Color(234, 179, 8, 190), "X");
                    default -> {
                    }
                }
            }
        }
    }

    private void drawSpecialTiles(Graphics2D g2, int offsetY) {
        drawPositions(g2, offsetY, waterTiles, "water", new Color(2, 132, 199, 180), "W");
        drawPositions(g2, offsetY, iceTiles, "ice", new Color(125, 211, 252, 180), "I");
        drawPositions(g2, offsetY, lavaTiles, "lava", new Color(234, 88, 12, 190), "H");
        drawPositions(g2, offsetY, laserTiles, "laser", new Color(225, 29, 72, 175), "L");
        drawPositions(g2, offsetY, switchTiles, "switch", new Color(16, 185, 129, 185), "S");
        drawPositions(g2, offsetY, closedGateTiles, "gate_closed", new Color(100, 116, 139, 210), "G");
        drawPositions(g2, offsetY, openGateTiles, "gate_open", new Color(134, 239, 172, 150), "g");
    }

    private void drawExitTile(Graphics2D g2, int offsetY) {
        if (exitPosition == null) {
            return;
        }
        int px = readInt(exitPosition, 0, "getX", "x") * tileSize;
        int py = offsetY + readInt(exitPosition, 0, "getY", "y") * tileSize;
        drawFilledTile(g2, "exit", px, py, new Color(234, 179, 8, 190), "X");
    }

    private void drawPositions(Graphics2D g2, int offsetY, Collection<Position> list, String spriteKey, Color fallback, String label) {
        if (list == null) {
            return;
        }
        for (Position pos : list) {
            if (pos == null) {
                continue;
            }
            int px = readInt(pos, 0, "getX", "x") * tileSize;
            int py = offsetY + readInt(pos, 0, "getY", "y") * tileSize;
            drawFilledTile(g2, spriteKey, px, py, fallback, label);
        }
    }

    private void drawFilledTile(Graphics2D g2, String spriteKey, int px, int py, Color fill, String label) {
        if (drawSprite(g2, spriteKey, px, py)) {
            return;
        }
        g2.setColor(fill);
        g2.fillRect(px + 1, py + 1, tileSize - 2, tileSize - 2);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2.drawString(label, px + tileSize / 2 - 4, py + tileSize / 2 + 4);
    }

    private void drawBlocks(Graphics2D g2, int offsetY) {
        if (blockGrid == null) {
            return;
        }
        for (int y = 0; y < blockGrid.length; y++) {
            if (blockGrid[y] == null) {
                continue;
            }
            for (int x = 0; x < blockGrid[y].length; x++) {
                Block block = blockGrid[y][x];
                if (block == null || !isActiveObject(block)) {
                    continue;
                }
                int px = x * tileSize;
                int py = offsetY + y * tileSize;
                String name = block.getClass().getSimpleName().toLowerCase();
                if (drawSprite(g2, name, px, py)) {
                    continue;
                }
                if (block instanceof IndestructibleBlock) {
                    g2.setColor(new Color(30, 41, 59));
                } else if (block instanceof DestructibleBlock) {
                    g2.setColor(new Color(180, 118, 62));
                } else if (block instanceof ReinforcedBlock) {
                    g2.setColor(new Color(71, 85, 105));
                } else {
                    g2.setColor(new Color(75, 85, 99));
                }
                g2.fillRect(px + 2, py + 2, tileSize - 4, tileSize - 4);
                g2.setColor(Color.BLACK);
                g2.drawRect(px + 2, py + 2, tileSize - 4, tileSize - 4);
            }
        }
    }

    private void drawPowerUps(Graphics2D g2, int offsetY) {
        for (PowerUp p : powerUps) {
            if (p == null || !isActiveObject(p) || readBoolean(p, false, "isCollected")) {
                continue;
            }
            Position pos = readPosition(p);
            if (pos == null) {
                continue;
            }
            int px = readInt(pos, 0, "getX", "x") * tileSize;
            int py = offsetY + readInt(pos, 0, "getY", "y") * tileSize;
            String typeName = readString(p, "POWERUP", "getType");
            if (!drawSprite(g2, typeName.toLowerCase(), px, py)) {
                g2.setColor(new Color(250