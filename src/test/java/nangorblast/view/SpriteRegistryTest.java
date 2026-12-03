package nangorblast.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Unit test buat pastiin lazy-loading cache dan fallback gambar di SpriteRegistry jalan aman
// Bagian : Valereo
class SpriteRegistryTest {

    @Test
    void cachesGeneratedFallbackSpriteAcrossCalls(@TempDir Path tempDir) {
        SpriteRegistry registry = new SpriteRegistry(tempDir);

        assertFalse(registry.isCached("bomb_normal"));
        Image first = registry.get("bomb_normal");
        Image second = registry.get("bomb_normal");

        assertNotNull(first);
        assertSame(first, second);
        assertTrue(registry.isCached("bomb_normal"));
    }

    @Test
    void loadsSpriteFromDiskWhenFileExists(@TempDir Path tempDir) throws IOException {
        Path tilesDir = tempDir.resolve("tiles");
        tilesDir.toFile().mkdirs();
        BufferedImage sample = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        ImageIO.write(sample, "png", tilesDir.resolve("tile_water.png").toFile());

        SpriteRegistry registry = new SpriteRegistry(tempDir);
        Image loaded = registry.get("tile_water");

        assertNotNull(loaded);
        assertEquals(16, loaded.getWidth(null));
        assertEquals(16, loaded.getHeight(null));
    }

    @Test
    void rejectsNullOrBlankSpriteKeys() {
        SpriteRegistry registry = new SpriteRegistry();

        assertThrows(IllegalArgumentException.class, () -> registry.get(null));
        assertThrows(IllegalArgumentException.class, () -> registry.get("   "));
    }

    @Test
    void loadsAllRegisteredFantasyPixelArtAssetsFromDisk() {
        SpriteRegistry registry = new SpriteRegistry();
        assertTrue(registry.getRegisteredKeys().size() >= 133, "Harus mendaftarkan seluruh 133+ sprite");

        for (String key : registry.getRegisteredKeys()) {
            Image img = registry.get(key);
            assertNotNull(img, "Sprite gagal dimuat: " + key);
            // Fallback berukuran 32x32, sedangkan semua aset PNG asli >= 64px lebarnya
            assertTrue(img.getWidth(null) >= 64, "Sprite jatuh ke fallback (file tidak ditemukan): " + key);
            assertTrue(img.getHeight(null) >= 64, "Tinggi sprite tidak sesuai: " + key);
        }
    }
}
