package nangorblast.engine;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import nangorblast.controller.PlayerCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Thread loop untuk memproses antrean input PlayerCommand dan update cooldown player (~60 Hz)
// Bagian : Valereo
public class PlayerActionLoop implements GameLoop {
    private static final Logger log = LoggerFactory.getLogger(PlayerActionLoop.class);
    private static final long POLL_MS = 16L;

    private final Game game;
    private final BlockingQueue<PlayerCommand> commandQueue = new LinkedBlockingQueue<>();
    private volatile boolean running = true;

    public PlayerActionLoop(Game game) {
        this.game = game;
    }

    public void enqueue(PlayerCommand command) {
        if (command != null) {
            commandQueue.offer(command);
        }
    }

    @Override
    public void run() {
        log.info("PlayerActionLoop dimulai.");
        long lastNano = System.nanoTime();
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                game.waitIfPaused();
                PlayerCommand cmd = commandQueue.poll(POLL_MS, TimeUnit.MILLISECONDS);
                long now = System.nanoTime();
                double dt = (now - lastNano) / 1_000_000_000.0;
                lastNano = now;

                if (cmd != null) {
                    game.handleCommand(cmd);
                }
                while (running) {
                    PlayerCommand extra = commandQueue.poll();
                    if (extra == null) {
                        break;
                    }
                    game.handleCommand(extra);
                }
                game.updatePlayers(dt);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("PlayerActionLoop berhenti.");
    }

    @Override
    public void stop() {
        running = false;
        game.signalStop();
    }
}
