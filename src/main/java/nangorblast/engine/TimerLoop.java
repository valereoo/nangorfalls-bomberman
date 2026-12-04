package nangorblast.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Thread loop untuk menghitung mundur timer permainan 1 detik sekali selama PLAYING (1 Hz)
// Bagian : Valereo
public class TimerLoop implements GameLoop {
    private static final Logger log = LoggerFactory.getLogger(TimerLoop.class);
    private static final long ONE_SECOND_MS = 1000L;

    private final Game game;
    private volatile boolean running = true;

    public TimerLoop(Game game) {
        this.game = game;
    }

    @Override
    public void run() {
        log.info("TimerLoop dimulai.");
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                game.waitIfPaused();
                Thread.sleep(ONE_SECOND_MS);
                game.waitIfPaused();
                game.decrementTimer();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("TimerLoop berhenti.");
    }

    @Override
    public void stop() {
        running = false;
        game.signalStop();
    }
}
