package nangorblast.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Thread loop untuk menggerakkan AI musuh biasa dan serangan Boss Leviathan (~30 Hz)
// Bagian : Valereo
public class EnemyLoop implements GameLoop {
    private static final Logger log = LoggerFactory.getLogger(EnemyLoop.class);
    private static final long TICK_MS = 33L;

    private final Game game;
    private volatile boolean running = true;

    public EnemyLoop(Game game) {
        this.game = game;
    }

    @Override
    public void run() {
        log.info("EnemyLoop dimulai.");
        long lastNano = System.nanoTime();
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                game.waitIfPaused();
                long now = System.nanoTime();
                double dt = Math.min(0.1, (now - lastNano) / 1_000_000_000.0);
                lastNano = now;

                game.updateEnemies(dt);
                Thread.sleep(TICK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("EnemyLoop berhenti.");
    }

    @Override
    public void stop() {
        running = false;
        game.signalStop();
    }
}
