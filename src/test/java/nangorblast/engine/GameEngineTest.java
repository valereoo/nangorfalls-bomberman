package nangorblast.engine;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit test buat memastikan GameEngine menjalankan & menghentikan thread loop tanpa deadlock
// Bagian : Valereo
class GameEngineTest {

    @Test
    void startRunsAllRegisteredLoopsWithCorrectThreadNames() throws InterruptedException {
        GameEngine engine = new GameEngine();
        CountDownLatch startedLatch = new CountDownLatch(2);
        AtomicReference<String> observedName1 = new AtomicReference<>();
        AtomicReference<String> observedName2 = new AtomicReference<>();

        engine.registerLoop("player-loop", createBlockingLoop(startedLatch, observedName1));
        engine.registerLoop("enemy-loop", createBlockingLoop(startedLatch, observedName2));

        assertEquals(2, engine.getLoopCount());
        assertEquals(List.of("player-loop", "enemy-loop"), engine.getThreadNames());

        engine.start();
        assertTrue(engine.isRunning());
        assertTrue(startedLatch.await(2, TimeUnit.SECONDS));
        assertEquals("player-loop", observedName1.get());
        assertEquals("enemy-loop", observedName2.get());

        engine.stop();
        assertFalse(engine.isRunning());
    }

    @Test
    void stopInterruptsBlockedLoopAndCallsStopHookCleanly() throws InterruptedException {
        GameEngine engine = new GameEngine();
        CountDownLatch startedLatch = new CountDownLatch(1);
        CountDownLatch exitedLatch = new CountDownLatch(1);
        AtomicBoolean stopCalled = new AtomicBoolean(false);

        engine.registerLoop("timer-loop", new GameLoop() {
            private volatile boolean active = true;

            @Override
            public void run() {
                startedLatch.countDown();
                while (active && !Thread.currentThread().isInterrupted()) {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                exitedLatch.countDown();
            }

            @Override
            public void stop() {
                active = false;
                stopCalled.set(true);
            }
        });

        engine.start();
        assertTrue(startedLatch.await(2, TimeUnit.SECONDS));

        engine.stop();
        assertTrue(stopCalled.get());
        assertTrue(exitedLatch.await(2, TimeUnit.SECONDS));
        assertFalse(engine.isRunning());
    }

    @Test
    void registerLoopRejectsInvalidArgsAndRunningState() {
        GameEngine engine = new GameEngine();

        assertThrows(IllegalArgumentException.class, () -> engine.registerLoop("", () -> {}));
        assertThrows(IllegalArgumentException.class, () -> engine.registerLoop("render-loop", null));

        engine.registerLoop("render-loop", () -> {});
        engine.start();
        assertThrows(IllegalStateException.class, () -> engine.registerLoop("extra-loop", () -> {}));
        engine.stop();
    }

    private GameLoop createBlockingLoop(CountDownLatch startedLatch, AtomicReference<String> threadNameOut) {
        return new GameLoop() {
            private volatile boolean active = true;

            @Override
            public void run() {
                threadNameOut.set(Thread.currentThread().getName());
                startedLatch.countDown();
                while (active && !Thread.currentThread().isInterrupted()) {
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            @Override
            public void stop() {
                active = false;
            }
        };
    }
}
