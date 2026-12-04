package nangorblast.engine;

import nangorblast.model.common.Position;
import nangorblast.model.entity.Leviathan;
import nangorblast.model.entity.PatrolEnemy;
import nangorblast.model.entity.Player;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Unit test buat pastiin perhitungan skor musuh, Boss, dan bonus WIN berjalan sesuai aturan
// Bagian : Valereo
class ScoreManagerTest {

    @Test
    void countsNormalEnemyBossAndWinBonusCorrectly() {
        ScoreManager sm = new ScoreManager();
        assertEquals(0, sm.getScore());

        sm.onEnemyDefeated(new PatrolEnemy(new Position(2, 2)));
        assertEquals(100, sm.getScore());

        sm.onEnemyDefeated(new Leviathan(new Position(5, 5)));
        assertEquals(600, sm.getScore());

        Player player = new Player(new Position(1, 1));
        int bonus = sm.applyWinBonus(player, 45);
        assertEquals(3 * 100 + 45 * 10, bonus);
        assertEquals(600 + 750, sm.getScore());

        sm.reset();
        assertEquals(0, sm.getScore());
    }
}
