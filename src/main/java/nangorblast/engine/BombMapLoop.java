package nangorblast.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Thread loop untuk update fuse bom, ledakan, mekanisme Gate/Switch, dan tabrakan (~60 Hz)
// Bagian : Valereo
public class BombMapLoop implements GameLoop {
    private static final Logger log = LoggerFactory.getLogger(BombMapLoop.class);
    private static final long TICK_MS = 16L;

    private final Game game;
    private volatile boolean running = true;

    public BombMapLoop(Game game) {
        this.game = game;
    }

    @Override
    public void run() {
        log.info("BombMapLoop dimulai.");
        long lastNano = System.nanoTime();
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                game.waitIfPaused();
                long now = System.nanoTime();
                double dt = Math.min(0.1, (now - lastNano) / 1_000_000_000.0);
                lastNano = now;

                game.updateBombsAndMap(dt);
                Thread.sleep(TICK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("BombMapLoop berhenti.");
    }

    @Override
    public void stop() {
        running = false;
        game.signalStop();
    }
}
