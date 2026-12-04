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

public class GameView extends JPanel {
    public static final int DEFAULT_GRID_WIDTH = 14;
    public static final int DEFAULT_GRID_HEIGHT = 10;
    public static final int DEFAULT_TILE_SIZE = 48;
    public static final int HUD_HEIGHT = 46;

    private int tileSize = DEFAULT_TILE_SIZE;
    private int gridWidth = DEFAULT_GRID_WIDTH;
    private int gridHeight = DEFAULT_GRID_HEIGHT;

    private char[][] mapGrid;
    private Collection<?> enemies = Collections.emptyList();
    private Collection<?> bombs = Collections.emptyList();
    private Collection<?> explosions = Collections.emptyList();
    private Collection<?> powerUps = Collections.emptyList();
    private Collection<?> warningTiles = Collections.emptyList();
    private Collection<?> activeAttackTiles = Collections.emptyList();

    private Object player;
    private Object boss;
    private String selectedBombType = "NORMAL";
    private String gameState = "PLAYING";
    private int score = 0;
    private int timerSeconds = 300;
    private String statusMessage = "";
    private Object spriteRegistry;

    public GameView() {
        setBackground(new Color(15, 23, 42));
        setPreferredSize(new Dimension(gridWidth * tileSize, gridHeight * tileSize + HUD_HEIGHT));
    }

    public GameView(Object spriteRegistry) {
        this();
        this.spriteRegistry = spriteRegistry;
    }

    public void setSpriteRegistry(Object spriteRegistry) {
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

    public void setMapGrid(char[][] mapGrid) {
        this.mapGrid = copyGrid(mapGrid);
        if (mapGrid != null && mapGrid.length > 0 && mapGrid[0] != null) {
            this.gridHeight = mapGrid.length;
            this.gridWidth = mapGrid[0].length;
            updatePreferredSize();
        }
        repaint();
    }

    public void setAttackOverlays(Collection<?> warningTiles, Collection<?> activeAttackTiles) {
        this.warningTiles = warningTiles == null ? Collections.emptyList() : warningTiles;
        this.activeAttackTiles = activeAttackTiles == null ? Collections.emptyList() : activeAttackTiles;
        repaint();
    }

    public void renderState(
            char[][] mapGrid,
            Object player,
            Collection<?> enemies,
            Object boss,
            Collection<?> bombs,
            Collection<?> explosions,
            Collection<?> powerUps,
            String selectedBombType,
            int score,
            int timerSeconds,
            String gameState,
            String statusMessage) {
        if (mapGrid != null) {
            this.mapGrid = copyGrid(mapGrid);
            if (mapGrid.length > 0 && mapGrid[0] != null) {
                this.gridHeight = mapGrid.length;
                this.gridWidth = mapGrid[0].length;
                updatePreferredSize();
            }
        }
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

    private char[][] copyGrid(char[][] src) {
        if (src == null) {
            return null;
        }
        char[][] out = new char[src.length][];
        for (int y = 0; y < src.length; y++) {
            out[y] = src[y] == null ? new char[0] : src[y].clone();
        }
        return out;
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
        drawBaseFloorAndTiles(g2, offsetY);
        drawDangerOverlays(g2, offsetY);
        drawPowerUps(g2, offsetY);
        drawBombs(g2, offsetY);
        drawExplosions(g2, offsetY);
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

    private void drawBaseFloorAndTiles(Graphics2D g2, int offsetY) {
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

                if (mapGrid != null && y < mapGrid.length && mapGrid[y] != null && x < mapGrid[y].length) {
                    drawSymbolTile(g2, mapGrid[y][x], px, py);
                }
            }
        }
    }

    private void drawSymbolTile(Graphics2D g2, char sym, int px, int py) {
        switch (sym) {
            case '#' -> drawBox(g2, "indestructibleblock", px, py, new Color(30, 41, 59), "#", Color.WHITE);
            case 'D' -> drawBox(g2, "destructibleblock", px, py, new Color(180, 118, 62), "D", Color.WHITE);
            case 'R' -> drawBox(g2, "reinforcedblock", px, py, new Color(71, 85, 105), "R", Color.WHITE);
            case 'W' -> drawBox(g2, "water", px, py, new Color(2, 132, 199, 185), "W", Color.WHITE);
            case 'I' -> drawBox(g2, "ice", px, py, new Color(125, 211, 252, 185), "I", Color.BLACK);
            case 'H' -> drawBox(g2, "lava", px, py, new Color(234, 88, 12, 195), "H", Color.WHITE);
            case 'L' -> drawBox(g2, "laser", px, py, new Color(225, 29, 72, 180), "L", Color.WHITE);
            case 'S' -> drawBox(g2, "switch", px, py, new Color(16, 185, 129, 190), "S", Color.WHITE);
            case 'G' -> drawBox(g2, "gate_closed", px, py, new Color(100, 116, 139, 215), "G", Color.WHITE);
            case 'g' -> drawBox(g2, "gate_open", px, py, new Color(134, 239, 172, 160), "g", Color.BLACK);
            case 'X' -> drawBox(g2, "exit", px, py, new Color(234, 179, 8, 195), "X", Color.BLACK);
            case '+', 'f', 's', 'r', 'h' -> drawPowerUpMarker(g2, String.valueOf(sym), px, py);
            default -> {
            }
        }
    }

    private void drawBox(Graphics2D g2, String spriteKey, int px, int py, Color fill, String label, Color textColor) {
        if (drawSprite(g2, spriteKey, px, py)) {
            return;
        }
        g2.setColor(fill);
        g2.fillRect(px + 2, py + 2, tileSize - 4, tileSize - 4);
        g2.setColor(Color.BLACK);
        g2.drawRect(px + 2, py + 2, tileSize - 4, tileSize - 4);
        g2.setColor(textColor);
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2.drawString(label, px + tileSize / 2 - 4, py + tileSize / 2 + 4);
    }

    private void drawPowerUps(Graphics2D g2, int offsetY) {
        for (Object p : powerUps) {
            if (p == null || !isActiveObject(p) || readBoolean(p, false, "isCollected")) {
                continue;
            }
            int[] xy = readCoords(p);
            if (xy == null) {
                continue;
            }
            int px = xy[0] * tileSize;
            int py = offsetY + xy[1] * tileSize;
            String typeName = readString(p, "POWERUP", "getType");
            if (!drawSprite(g2, typeName.toLowerCase(), px, py)) {
                drawPowerUpMarker(g2, powerUpSymbol(typeName), px, py);
            }
        }
    }

    private void drawPowerUpMarker(Graphics2D g2, String symbol, int px, int py) {
        g2.setColor(new Color(250, 204, 21));
        g2.fillOval(px + 8, py + 8, tileSize - 16, tileSize - 16);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString(symbol, px + tileSize / 2 - 4, py + tileSize / 2 + 4);
    }

    private String powerUpSymbol(String typeName) {
        return switch (typeName.toUpperCase()) {
            case "BOMB_UP", "BOMBUP", "+" -> "+";
            case "FIRE_UP", "FIREUP", "F" -> "f";
            case "SPEED_UP", "SPEEDUP", "S" -> "s";
            case "REMOTE_DETONATOR", "REMOTE", "R" -> "r";
            case "HEART", "H" -> "h";
            default -> "?";
        };
    }

    private void drawBombs(Graphics2D g2, int offsetY) {
        for (Object bomb : bombs) {
            if (bomb == null || !isActiveObject(bomb)) {
                continue;
            }
            int[] xy = readCoords(bomb);
            if (xy == null) {
                continue;
            }
            int px = xy[0] * tileSize;
            int py = offsetY + xy[1] * tileSize;
            String typeName = resolveBombType(bomb);
            if (!drawSprite(g2, typeName.toLowerCase() + "_bomb", px, py)) {
                Color color = switch (typeName.toUpperCase()) {
                    case "PUMPED" -> new Color(220, 38, 38);
                    case "REMOTE" -> new Color(14, 165, 233);
                    default -> new Color(24, 24, 27);
                };
                g2.setColor(color);
                g2.fillOval(px + 7, py + 7, tileSize - 14, tileSize - 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.drawString(typeName.substring(0, 1), px + tileSize / 2 - 3, py + tileSize / 2 + 4);
            }
        }
    }

    private String resolveBombType(Object bomb) {
        String typeStr = readString(bomb, "", "getType");
        if (!typeStr.isBlank()) {
            return typeStr;
        }
        String cls = bomb.getClass().getSimpleName().toUpperCase();
        if (cls.startsWith("PUMPED")) {
            return "PUMPED";
        }
        if (cls.startsWith("REMOTE")) {
            return "REMOTE";
        }
        return "NORMAL";
    }

    private void drawExplosions(Graphics2D g2, int offsetY) {
        for (Object exp : explosions) {
            if (exp == null || !isActiveObject(exp) || readBoolean(exp, false, "isExpired")) {
                continue;
            }
            Collection<?> tiles = readTilesCollection(exp);
            for (Object item : tiles) {
                int[] xy = readCoords(item);
                if (xy == null) {
                    continue;
                }
                int px = xy[0] * tileSize;
                int py = offsetY + xy[1] * tileSize;
                if (!drawSprite(g2, "explosion", px, py)) {
                    g2.setColor(new Color(251, 146, 60, 215));
                    g2.fillRect(px + 3, py + 3, tileSize - 6, tileSize - 6);
                }
            }
        }
    }

    private void drawDangerOverlays(Graphics2D g2, int offsetY) {
        if ((warningTiles == null || warningTiles.isEmpty()) && (activeAttackTiles == null || activeAttackTiles.isEmpty())) {
            return;
        }
        Graphics2D overlay = (Graphics2D) g2.create();
        overlay.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));

        if (warningTiles != null) {
            for (Object item : warningTiles) {
                int[] xy = readCoords(item);
                if (xy == null) {
                    continue;
                }
                int px = xy[0] * tileSize;
                int py = offsetY + xy[1] * tileSize;
                overlay.setColor(new Color(245, 158, 11));
                overlay.fillRect(px, py, tileSize, tileSize);
                overlay.setColor(Color.BLACK);
                overlay.setFont(new Font("SansSerif", Font.BOLD, 14));
                overlay.drawString("!", px + tileSize / 2 - 3, py + tileSize / 2 + 5);
            }
        }

        if (activeAttackTiles != null) {
            overlay.setColor(new Color(239, 68, 68));
            for (Object item : activeAttackTiles) {
                int[] xy = readCoords(item);
                if (xy == null) {
                    continue;
                }
                int px = xy[0] * tileSize;
                int py = offsetY + xy[1] * tileSize;
                overlay.fillRect(px, py, tileSize, tileSize);
            }
        }
        overlay.dispose();
    }

    private void drawEnemies(Graphics2D g2, int offsetY) {
        for (Object enemy : enemies) {
            if (enemy == null || !isEntityAlive(enemy)) {
                continue;
            }
            int[] xy = readCoords(enemy);
            if (xy == null) {
                continue;
            }
            int px = xy[0] * tileSize;
            int py = offsetY + xy[1] * tileSize;
            if (!drawSprite(g2, enemy.getClass().getSimpleName().toLowerCase(), px, py)) {
                g2.setColor(new Color(168, 85, 247));
                g2.fillRoundRect(px + 6, py + 6, tileSize - 12, tileSize - 12, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.drawString("E", px + tileSize / 2 - 4, py + tileSize / 2 + 4);
            }
        }
    }

    private void drawBoss(Graphics2D g2, int offsetY) {
        if (boss == null || !isEntityAlive(boss)) {
            return;
        }
        int[] xy = readCoords(boss);
        if (xy == null) {
            return;
        }
        int px = xy[0] * tileSize;
        int py = offsetY + xy[1] * tileSize;
        String key = boss.getClass().getSimpleName().toLowerCase();
        if (!drawSprite(g2, key, px, py)) {
            boolean vuln = readBoolean(boss, false, "isVulnerable");
            g2.setColor(vuln ? new Color(250, 204, 21) : new Color(220, 38, 38));
            g2.fillRoundRect(px + 3, py + 3, tileSize - 6, tileSize - 6, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("B", px + tileSize / 2 - 4, py + tileSize / 2 + 4);
        }
    }

    private void drawPlayer(Graphics2D g2, int offsetY) {
        if (player == null || !isEntityAlive(player)) {
            return;
        }
        int[] xy = readCoords(player);
        if (xy == null) {
            return;
        }
        int px = xy[0] * tileSize;
        int py = offsetY + xy[1] * tileSize;
        if (!drawSprite(g2, "player", px, py)) {
            boolean invuln = readBoolean(player, false, "isInvulnerable");
            g2.setColor(invuln ? new Color(134, 239, 172) : new Color(34, 197, 94));
            g2.fillOval(px + 6, py + 6, tileSize - 12, tileSize - 12);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("P", px + tileSize / 2 - 4, py + tileSize / 2 + 4);
        }
    }

    private void drawStateBanner(Graphics2D g2, int offsetY) {
        boolean showOverlay = "PAUSED".equalsIgnoreCase(gameState)
                || "WIN".equalsIgnoreCase(gameState)
                || "LOSE".equalsIgnoreCase(gameState)
                || (statusMessage != null && !statusMessage.isBlank());
        if (!showOverlay) {
            return;
        }
        String text = (statusMessage != null && !statusMessage.isBlank()) ? statusMessage : gameState;
        int centerY = offsetY + (gridHeight * tileSize) / 2;
        g2.setColor(new Color(15, 23, 42, 185));
        g2.fillRect(0, centerY - 26, getWidth(), 52);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString(text, 24, centerY + 7);
    }

    private boolean drawSprite(Graphics2D g2, String key, int px, int py) {
        if (spriteRegistry == null || key == null) {
            return false;
        }
        try {
            Method m = spriteRegistry.getClass().getMethod("getSprite", String.class);
            Object val = m.invoke(spriteRegistry, key);
            if (val instanceof Image img) {
                g2.drawImage(img, px, py, tileSize, tileSize, null);
                return true;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return false;
    }

    private boolean isActiveObject(Object target) {
        return readBoolean(target, true, "isActive");
    }

    private boolean isEntityAlive(Object entity) {
        if (entity == null) {
            return false;
        }
        if (readBoolean(entity, true, "isAlive")) {
            return true;
        }
        if (readBoolean(entity, false, "isDefeated")) {
            return false;
        }
        return readInt(entity, 1, "getHealth") > 0;
    }

    private int[] readCoords(Object target) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod("getPosition");
            Object pos = m.invoke(target);
            if (pos != null) {
                int x = readInt(pos, -1, "getX", "x");
                int y = readInt(pos, -1, "getY", "y");
                if (x >= 0 && y >= 0) {
                    return new int[]{x, y};
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        int x = readInt(target, -1, "getX", "x");
        int y = readInt(target, -1, "getY", "y");
        return (x >= 0 && y >= 0) ? new int[]{x, y} : null;
    }

    private Collection<?> readTilesCollection(Object exp) {
        for (String methodName : new String[]{"getAffectedTiles", "getTiles", "getArea"}) {
            try {
                Method m = exp.getClass().getMethod(methodName);
                Object res = m.invoke(exp);
                if (res instanceof Collection<?> col) {
                    return col;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return Collections.emptyList();
    }

    private int readInt(Object target, int defaultValue, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res instanceof Number num) {
                    return num.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return defaultValue;
    }

    private boolean readBoolean(Object target, boolean defaultValue, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res instanceof Boolean b) {
                    return b;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return defaultValue;
    }

    private String readString(Object target, String defaultValue, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res != null) {
                    return res.toString();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return defaultValue;
    }
}