package nangorblast.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cache gambar sprite berbasis lazy-loading untuk tampilan GUI Swing (B01).
 * Mendukung seluruh 133 aset pixel-art top-down (tiles, 4-arah karakter P1 & P2,
 * musuh, Boss Leviathan + 4 pola serangan, bomb, ledakan, power-up, efek air, dan UI)
 * serta menyediakan fallback grafis otomatis jika file gambar belum tersedia.
 * Pemilik modul: Anggota 4 (Valereo Jibril Al Buchori).
 */
public class SpriteRegistry {
    private static final Logger log = LoggerFactory.getLogger(SpriteRegistry.class);
    private static final int FALLBACK_SIZE = 32;

    private final Path baseDir;
    private final Map<String, Image> sprites;
    private final Map<String, String> keyToRelativePath;

    public SpriteRegistry() {
        this(Path.of("assets", "sprites"));
    }

    public SpriteRegistry(Path baseDir) {
        this.baseDir = baseDir != null ? baseDir : Path.of("assets", "sprites");
        this.sprites = new ConcurrentHashMap<>();
        this.keyToRelativePath = createDefaultPathMapping();
    }

    private static Map<String, String> createDefaultPathMapping() {
        Map<String, String> map = new ConcurrentHashMap<>();

        // Tiles & Blocks (Blue Resort — 18 sprites)
        map.put("tile_floor", "tiles/tile_ground.png");
        map.put("tile_ground", "tiles/tile_ground.png");
        map.put("tile_water", "tiles/tile_water.png");
        map.put("tile_water_2", "tiles/tile_water_2.png");
        map.put("tile_water_splash_1", "tiles/tile_water_splash_1.png");
        map.put("tile_water_splash_2", "tiles/tile_water_splash_2.png");
        map.put("tile_switch", "tiles/tile_switch.png");
        map.put("tile_switch_pressed", "tiles/tile_switch_pressed.png");
        map.put("tile_gate_closed", "tiles/tile_gate_closed.png");
        map.put("tile_gate_open", "tiles/tile_gate_open.png");
        map.put("tile_gate_pending", "tiles/tile_gate_pending.png");
        map.put("tile_exit", "tiles/tile_exit.png");
        map.put("tile_exit_locked", "tiles/tile_exit_locked.png");
        map.put("block_indestructible", "tiles/block_indestructible.png");
        map.put("block_destructible", "tiles/block_destructible.png");
        map.put("block_destructible_break_1", "tiles/block_destructible_break_1.png");
        map.put("block_destructible_break_2", "tiles/block_destructible_break_2.png");
        map.put("block_destructible_break_3", "tiles/block_destructible_break_3.png");
        map.put("block_destructible_break_4", "tiles/block_destructible_break_4.png");

        // Players P1 & P2 Co-op (4 arah + walk cycle + hurt + death — 32 sprites)
        for (String p : new String[]{"player_1", "player_2"}) {
            map.put(p, "player/" + p + ".png");
            for (String dir : new String[]{"down", "up", "left", "right"}) {
                map.put(p + "_" + dir, "player/" + p + "_" + dir + ".png");
                map.put(p + "_" + dir + "_walk1", "player/" + p + "_" + dir + "_walk1.png");
                map.put(p + "_" + dir + "_walk2", "player/" + p + "_" + dir + "_walk2.png");
            }
            map.put(p + "_hurt", "player/" + p + "_hurt.png");
            map.put(p + "_death_1", "player/" + p + "_death_1.png");
            map.put(p + "_death_2", "player/" + p + "_death_2.png");
        }

        // Enemies (Patrol & Chase — 10 sprites)
        map.put("enemy_patrol", "enemies/enemy_patrol.png");
        map.put("enemy_patrol_left", "enemies/enemy_patrol_left.png");
        map.put("enemy_patrol_right", "enemies/enemy_patrol_right.png");
        map.put("enemy_patrol_alert", "enemies/enemy_patrol_alert.png");
        map.put("enemy_patrol_death", "enemies/enemy_patrol_death.png");
        map.put("enemy_chase", "enemies/enemy_chase.png");
        map.put("enemy_chase_left", "enemies/enemy_chase_left.png");
        map.put("enemy_chase_right", "enemies/enemy_chase_right.png");
        map.put("enemy_chase_charge", "enemies/enemy_chase_charge.png");
        map.put("enemy_chase_death", "enemies/enemy_chase_death.png");

        // Boss Leviathan & 4 Pola Serangan (29 sprites)
        map.put("boss_leviathan", "boss/boss_leviathan.png");
        map.put("boss_leviathan_left", "boss/boss_leviathan_left.png");
        map.put("boss_leviathan_right", "boss/boss_leviathan_right.png");
        map.put("boss_leviathan_attack", "boss/boss_leviathan_attack.png");
        map.put("boss_leviathan_vulnerable", "boss/boss_leviathan_vulnerable.png");
        map.put("boss_leviathan_vulnerable_2", "boss/boss_leviathan_vulnerable_2.png");
        map.put("boss_leviathan_death", "boss/boss_leviathan_death.png");
        map.put("warning_marker", "boss/warning_marker.png");
        map.put("warning_marker_2", "boss/warning_marker_2.png");
        map.put("attack_tail_splash_1", "boss/attack_tail_splash_1.png");
        map.put("attack_tail_splash_2", "boss/attack_tail_splash_2.png");
        map.put("attack_angler_smash_horizontal", "boss/attack_angler_smash_horizontal.png");
        map.put("attack_angler_smash_vertical", "boss/attack_angler_smash_vertical.png");
        map.put("attack_angler_smash_cap_up", "boss/attack_angler_smash_cap_up.png");
        map.put("attack_angler_smash_cap_down", "boss/attack_angler_smash_cap_down.png");
        map.put("attack_angler_smash_cap_left", "boss/attack_angler_smash_cap_left.png");
        map.put("attack_angler_smash_cap_right", "boss/attack_angler_smash_cap_right.png");
        map.put("attack_bubble", "boss/attack_bubble.png");
        map.put("attack_bubble_2", "boss/attack_bubble_2.png");
        map.put("attack_bubble_pop", "boss/attack_bubble_pop.png");
        map.put("attack_tsunami", "boss/attack_tsunami.png");
        map.put("attack_tsunami_horizontal_1", "boss/attack_tsunami_horizontal_1.png");
        map.put("attack_tsunami_horizontal_2", "boss/attack_tsunami_horizontal_2.png");
        map.put("attack_tsunami_vertical_1", "boss/attack_tsunami_vertical_1.png");
        map.put("attack_tsunami_vertical_2", "boss/attack_tsunami_vertical_2.png");
        map.put("attack_tsunami_cap_up", "boss/attack_tsunami_cap_up.png");
        map.put("attack_tsunami_cap_down", "boss/attack_tsunami_cap_down.png");
        map.put("attack_tsunami_cap_left", "boss/attack_tsunami_cap_left.png");
        map.put("attack_tsunami_cap_right", "boss/attack_tsunami_cap_right.png");

        // Bombs (Normal, Pumped, Remote + 3 pulse frames — 12 sprites)
        for (String b : new String[]{"bomb_normal", "bomb_pumped", "bomb_remote"}) {
            map.put(b, "bombs/" + b + ".png");
            map.put(b + "_1", "bombs/" + b + "_1.png");
            map.put(b + "_2", "bombs/" + b + "_2.png");
            map.put(b + "_3", "bombs/" + b + "_3.png");
        }

        // Explosions (center, horizontal, vertical + 3 frames + 4 directional caps — 16 sprites)
        for (String e : new String[]{"explosion_center", "explosion_beam_horizontal", "explosion_beam_vertical"}) {
            map.put(e, "explosions/" + e + ".png");
            map.put(e + "_1", "explosions/" + e + "_1.png");
            map.put(e + "_2", "explosions/" + e + "_2.png");
            map.put(e + "_3", "explosions/" + e + "_3.png");
        }
        map.put("explosion_cap_up", "explosions/explosion_cap_up.png");
        map.put("explosion_cap_down", "explosions/explosion_cap_down.png");
        map.put("explosion_cap_left", "explosions/explosion_cap_left.png");
        map.put("explosion_cap_right", "explosions/explosion_cap_right.png");

        // Power-Ups (6 sprites)
        map.put("powerup_bomb_up", "powerups/powerup_bomb_up.png");
        map.put("powerup_fire_up", "powerups/powerup_fire_up.png");
        map.put("powerup_speed_up", "powerups/powerup_speed_up.png");
        map.put("powerup_remote", "powerups/powerup_remote.png");
        map.put("powerup_heart", "powerups/powerup_heart.png");
        map.put("powerup_kick", "powerups/powerup_kick.png");

        // Status & World Effects (8 sprites)
        map.put("water_ripple_overlay_1", "effects/water_ripple_overlay_1.png");
        map.put("water_ripple_overlay_2", "effects/water_ripple_overlay_2.png");
        map.put("shield_invulnerable_1", "effects/shield_invulnerable_1.png");
        map.put("shield_invulnerable_2", "effects/shield_invulnerable_2.png");
        map.put("kick_trail_horizontal", "effects/kick_trail_horizontal.png");
        map.put("kick_trail_vertical", "effects/kick_trail_vertical.png");
        map.put("score_100", "effects/score_100.png");
        map.put("score_500", "effects/score_500.png");

        // UI & HUD (2 sprites)
        map.put("ui_heart", "ui/ui_heart.png");
        map.put("title_logo", "ui/title_logo.png");
        map.put("menu_bg", "ui/menu_bg.png");

        return map;
    }

    /**
     * Mengembalikan sprite untuk key tertentu; memuat sekali lalu menyimpannya di cache.
     */
    public Image get(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Sprite key tidak boleh null atau kosong.");
        }
        return sprites.computeIfAbsent(key, this::loadOrFallback);
    }

    public Set<String> getRegisteredKeys() {
        return Collections.unmodifiableSet(keyToRelativePath.keySet());
    }

    public boolean isCached(String key) {
        return key != null && sprites.containsKey(key);
    }

    public void registerPath(String key, String relativePath) {
        if (key != null && !key.isBlank() && relativePath != null && !relativePath.isBlank()) {
            keyToRelativePath.put(key, relativePath);
            sprites.remove(key);
        }
    }

    public void clearCache() {
        sprites.clear();
    }

    private Image loadOrFallback(String key) {
        String relPath = keyToRelativePath.getOrDefault(key, key + ".png");
        Path filePath = baseDir.resolve(relPath);
        if (Files.isRegularFile(filePath)) {
            try {
                BufferedImage image = ImageIO.read(filePath.toFile());
                if (image != null) {
                    log.debug("Sprite '{}' dimuat dari {}", key, filePath);
                    return image;
                }
            } catch (IOException e) {
                log.warn("Gagal memuat sprite '{}' dari {}: {}", key, filePath, e.getMessage());
            }
        }
        return createFallbackSprite(key);
    }

    private BufferedImage createFallbackSprite(String key) {
        BufferedImage img = new BufferedImage(FALLBACK_SIZE, FALLBACK_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = resolveColor(key);
        String label = resolveLabel(key);

        g.setColor(fill);
        g.fillRoundRect(2, 2, FALLBACK_SIZE - 4, FALLBACK_SIZE - 4, 6, 6);
        g.setColor(fill.darker());
        g.drawRoundRect(2, 2, FALLBACK_SIZE - 5, FALLBACK_SIZE - 5, 6, 6);

        if (!label.isEmpty()) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            FontMetrics fm = g.getFontMetrics();
            int x = (FALLBACK_SIZE - fm.stringWidth(label)) / 2;
            int y = (FALLBACK_SIZE - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(label, x, y);
        }

        g.dispose();
        return img;
    }

    private static Color resolveColor(String key) {
        if (key.startsWith("tile_water")) return new Color(30, 109, 168);
        if (key.startsWith("tile_switch")) return new Color(217, 161, 38);
        if (key.startsWith("tile_gate_open")) return new Color(108, 242, 190);
        if (key.startsWith("tile_gate")) return new Color(85, 93, 112);
        if (key.startsWith("tile_exit")) return new Color(34, 181, 132);
        if (key.startsWith("block_indestructible")) return new Color(82, 90, 105);
        if (key.startsWith("block_destructible")) return new Color(158, 92, 49);
        if (key.startsWith("player_1")) return new Color(40, 98, 186);
        if (key.startsWith("player_2")) return new Color(199, 44, 56);
        if (key.startsWith("enemy_patrol")) return new Color(40, 168, 149);
        if (key.startsWith("enemy_chase")) return new Color(74, 69, 94);
        if (key.startsWith("boss_leviathan_vulnerable")) return new Color(245, 189, 66);
        if (key.startsWith("boss_leviathan")) return new Color(30, 125, 143);
        if (key.startsWith("warning_marker")) return new Color(217, 44, 35);
        if (key.startsWith("bomb_normal")) return new Color(47, 53, 69);
        if (key.startsWith("bomb_pumped")) return new Color(168, 46, 30);
        if (key.startsWith("bomb_remote")) return new Color(142, 124, 184);
        if (key.startsWith("explosion")) return new Color(242, 103, 22);
        return new Color(105, 115, 133);
    }

    private static String resolveLabel(String key) {
        if (key.startsWith("tile_water")) return "~";
        if (key.startsWith("tile_switch")) return "S";
        if (key.startsWith("tile_gate_open")) return "g";
        if (key.startsWith("tile_gate")) return "G";
        if (key.startsWith("tile_exit")) return "X";
        if (key.startsWith("player_1")) return "P1";
        if (key.startsWith("player_2")) return "P2";
        if (key.startsWith("enemy_patrol")) return "EP";
        if (key.startsWith("enemy_chase")) return "EC";
        if (key.startsWith("boss_leviathan_vulnerable")) return "B*";
        if (key.startsWith("boss_leviathan")) return "B";
        if (key.startsWith("warning_marker")) return "!";
        if (key.startsWith("bomb_normal")) return "N";
        if (key.startsWith("bomb_pumped")) return "P";
        if (key.startsWith("bomb_remote")) return "R";
        return "";
    }
}
