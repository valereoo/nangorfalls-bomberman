package nangorblast.engine;

import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Thread loop untuk memicu gambar ulang tampilan GUI Swing secara berkala (~60 Hz)
// Bagian : Valereo
public class RenderLoop implements GameLoop {
    private static final Logger log = LoggerFactory.getLogger(RenderLoop.class);
    private static final long FRAME_MS = 16L;

    private final Game game;
    private final Consumer<Game> renderCallback;
    private volatile boolean running = true;

    public RenderLoop(Game game, Consumer<Game> renderCallback) {
        this.game = game;
        this.renderCallback = renderCallback;
    }

    @Override
    public void run() {
        log.info("RenderLoop dimulai.");
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                if (renderCallback != null) {
                    renderCallback.accept(game);
                }
                Thread.sleep(FRAME_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("RenderLoop berhenti.");
    }

    @Override
    public void stop() {
        running = false;
    }
}
