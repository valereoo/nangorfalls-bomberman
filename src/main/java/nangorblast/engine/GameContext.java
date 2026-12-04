package nangorblast.engine;

import java.util.Collections;
import java.util.List;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Enemy;
import nangorblast.model.entity.Player;
import nangorblast.model.map.GameMap;

// Tampilan read-only dari state Game buat dipakai AI musuh, Boss, dan mekanisme map
// Bagian : Valereo
public class GameContext {
    private final Game game;

    public GameContext(Game game) {
        this.game = game;
    }

    public GameMap getMap() {
        return game.getCurrentMap();
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(game.getPlayers());
    }

    public List<Enemy> getEnemies() {
        return game.getEnemies().activeItems();
    }

    // Cari pemain yang masih hidup dengan jarak Manhattan paling dekat ke posisi p
    public Player nearestPlayer(Position p) {
        if (p == null) {
            return null;
        }
        Player nearest = null;
        int bestDist = Integer.MAX_VALUE;
        for (Player player : game.getPlayers()) {
            if (player != null && player.isAlive() && player.getPosition() != null) {
                int dist = p.distanceTo(player.getPosition());
                if (dist < bestDist) {
                    bestDist = dist;
                    nearest = player;
                }
            }
        }
        return nearest;
    }
}
