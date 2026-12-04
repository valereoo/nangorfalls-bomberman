package nangorblast.model.entity;

import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {

    @Test
    void initializesDefaultStatsAndRespectsCaps() {
        Player player = new Player(new Position(1, 1));
        assertEquals(Player.DEFAULT_LIVES, player.getLives());
        assertEquals(Player.DEFAULT_BOMB_CAPACITY, player.getBombCapacity());
        assertEquals(Player.DEFAULT_BLAST_RANGE, player.getBlastRange());

        for (int i = 0; i < 10; i++) {
            player.increaseBombCapacity();
            player.increaseBlastRange();
            player.addLife();
            player.increaseSpeed(1.0);
        }
        assertEquals(Player.MAX_BOMB_CAPACITY, player.getBombCapacity());
        assertEquals(Player.MAX_BLAST_RANGE, player.getBlastRange());
        assertEquals(Player.MAX_LIVES, player.getLives());
        assertEquals(Player.MAX_SPEED, player.getSpeed());
    }

    @Test
    void tracksActiveBombsAndKickQuota() {
        Player player = new Player(new Position(2, 2));
        assertTrue(player.canPlaceBomb());
        player.onBombPlaced();
        assertFalse(player.canPlaceBomb());
        player.onBombExploded();
        assertTrue(player.canPlaceBomb());

        assertFalse(player.isBombKickUnlocked());
        player.addKickQuota(2);
        assertTrue(player.isBombKickUnlocked());
        assertEquals(2, player.getKickQuota());
        assertTrue(player.consumeKickQuota());
        assertEquals(1, player.getKickQuota());
    }

    @Test
    void becomesInvulnerableAfterDamageAndRecovers() {
        Player player = new Player(new Position(1, 1));
        player.takeDamage(1);
        assertEquals(2, player.getLives());
        assertTrue(player.isInvulnerable());

        // Damage kedua saat invulnerable harus diabaikan
        player.takeDamage(1);
        assertEquals(2, player.getLives());

        player.update(Player.INVULNERABILITY_DURATION + 0.1);
        assertFalse(player.isInvulnerable());
    }
}
