package nangorblast.engine;

import nangorblast.model.entity.BossEnemy;
import nangorblast.model.entity.Enemy;
import nangorblast.model.entity.Player;

// Pengelola perhitungan skor permainan (musuh biasa, Boss Leviathan, dan bonus saat WIN)
// Bagian : Valereo
public class ScoreManager {
    public static final int NORMAL_ENEMY_SCORE = 100;
    public static final int BOSS_ENEMY_SCORE = 500;
    public static final int WIN_LIFE_BONUS = 100;
    public static final int WIN_TIME_BONUS_PER_SECOND = 10;

    private int score = 0;

    // Tambah skor saat musuh atau Boss berhasil dikalahkan
    public synchronized int onEnemyDefeated(Enemy enemy) {
        if (enemy == null) {
            return score;
        }
        int points = NORMAL_ENEMY_SCORE;
        if (enemy instanceof BossEnemy) {
            points = BOSS_ENEMY_SCORE;
        }
        score += points;
        return score;
    }

    // Bonus akhir hanya diberikan saat pemain menang: 100 per sisa nyawa + 10 per sisa detik
    public synchronized int applyWinBonus(Player player, int timeLeft) {
        int lifeBonus = 0;
        if (player != null && player.getLives() > 0) {
            lifeBonus = player.getLives() * WIN_LIFE_BONUS;
        }
        int safeTime = Math.max(0, timeLeft);
        int bonus = lifeBonus + safeTime * WIN_TIME_BONUS_PER_SECOND;
        score += bonus;
        return bonus;
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized void reset() {
        score = 0;
    }
}
