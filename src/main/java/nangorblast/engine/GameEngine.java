package nangorblast.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Pengelola thread untuk menjalankan dan menghentikan seluruh GameLoop paralel tanpa deadlock
// Bagian : Valereo
public class GameEngine {
    private static final Logger log = LoggerFactory.getLogger(GameEngine.class);
    private static final long JOIN_TIMEOUT_MS = 1000L;

    private final Map<String, GameLoop> loops;
    private final List<Thread> threads;
    private volatile boolean running;

    public GameEngine() {
        this.loops = new LinkedHashMap<>();
        this.threads = new ArrayList<>();
        this.running = false;
    }

    public GameEngine(Map<String, GameLoop> namedLoops) {
        this();
        if (namedLoops != null) {
            for (Map.Entry<String, GameLoop> entry : namedLoops.entrySet()) {
                registerLoop(entry.getKey(), entry.getValue());
            }
        }
    }

    // Daftarkan satu GameLoop beserta nama thread-nya (dipakai di log SLF4J)
    public synchronized void registerLoop(String threadName, GameLoop loop) {
        if (running) {
            throw new IllegalStateException("Tidak bisa mendaftarkan loop saat GameEngine sedang berjalan.");
        }
        if (threadName == null || threadName.isBlank()) {
            throw new IllegalArgumentException("Nama thread tidak boleh kosong.");
        }
        if (loop == null) {
            throw new IllegalArgumentException("GameLoop tidak boleh null.");
        }
        loops.put(threadName, loop);
    }

    // Jalankan semua GameLoop yang terdaftar pada thread terpisah
    public synchronized void start() {
        if (running) {
            log.warn("GameEngine sudah berjalan, panggilan start() diabaikan.");
            return;
        }
        threads.clear();
        running = true;
        for (Map.Entry<String, GameLoop> entry : loops.entrySet()) {
            Thread t = new Thread(entry.getValue(), entry.getKey());
            t.setDaemon(true);
            threads.add(t);
            t.start();
        }
        log.info("GameEngine menjalankan {} loop paralel: {}", threads.size(), loops.keySet());
    }

    // Hentikan semua loop lewat flag stop(), interrupt thread yang menunggu, lalu join dengan batas waktu
    public synchronized void stop() {
        if (!running && threads.isEmpty()) {
            return;
        }
        running = false;
        for (GameLoop loop : loops.values()) {
            loop.stop();
        }
        for (Thread t : threads) {
            t.interrupt();
        }
        for (Thread t : threads) {
            try {
                t.join(JOIN_TIMEOUT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interupsi saat menunggu thread {} berhenti.", t.getName());
            }
        }
        threads.clear();
        log.info("GameEngine berhenti dengan bersih.");
    }

    public boolean isRunning() {
        return running;
    }

    public synchronized int getLoopCount() {
        return loops.size();
    }

    public synchronized List<String> getThreadNames() {
        return Collections.unmodifiableList(new ArrayList<>(loops.keySet()));
    }
}
