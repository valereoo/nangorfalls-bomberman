package nangorblast.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

// Unit test buat pastiin Registry thread-safe dan snapshot activeItems() aman
// Bagian : Valereo
class RegistryTest {

    // Objek dummy sederhana buat ngetes Registry tanpa perlu kelas entity lain
    private static final class DummyObject extends GameObject {
        DummyObject(Position pos) {
            super(pos);
        }

        @Override
        public void update(double dt) {
            // Kosong, cuma buat kebutuhan test
        }
    }

    @Test
    void addsRemovesAndIgnoresNullOrDuplicateItems() {
        Registry<DummyObject> registry = new Registry<>();
        DummyObject obj1 = new DummyObject(new Position(1, 1));
        DummyObject obj2 = new DummyObject(new Position(2, 3));

        registry.add(null);
        registry.add(obj1);
        registry.add(obj1); // duplikat harusnya di-skip
        registry.add(obj2);

        assertEquals(2, registry.size());
        assertEquals(List.of(obj1, obj2), registry.activeItems());

        registry.remove(obj1);
        registry.remove(null);
        assertEquals(1, registry.size());
        assertEquals(List.of(obj2), registry.activeItems());
    }

    @Test
    void activeItemsReturnsIsolatedSnapshotAndCleanInactiveRemovesDeadItems() {
        Registry<DummyObject> registry = new Registry<>();
        DummyObject a = new DummyObject(new Position(0, 0));
        DummyObject b = new DummyObject(new Position(1, 2));
        registry.add(a);
        registry.add(b);

        List<DummyObject> snapshot = registry.activeItems();
        assertEquals(2, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(a));

        a.deactivate();
        // Snapshot lama tetap utuh, tapi panggilan activeItems() baru cuma ngembaliin b
        assertEquals(2, snapshot.size());
        assertEquals(1, registry.activeItems().size());
        assertEquals(2, registry.size());

        registry.cleanInactive();
        assertEquals(1, registry.size());
        assertTrue(registry.activeItems().contains(b));
        assertFalse(registry.activeItems().contains(a));

        registry.clear();
        assertEquals(0, registry.size());
    }

    @Test
    void handlesConcurrentAccessAcrossMultipleThreadsSafely() throws InterruptedException {
        Registry<DummyObject> registry = new Registry<>();
        int threadCount = 4;
        int itemsPerThread = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int tid = t;
            pool.submit(() -> {
                try {
                    for (int i = 0; i < itemsPerThread; i++) {
                        DummyObject obj = new DummyObject(new Position(tid, i));
                        registry.add(obj);
                        if (i % 2 == 0) {
                            obj.deactivate();
                        }
                        if (i % 20 == 0) {
                            registry.activeItems();
                            registry.cleanInactive();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        pool.shutdown();

        registry.cleanInactive();
        assertEquals(threadCount * (itemsPerThread / 2), registry.size());
        assertEquals(registry.size(), registry.activeItems().size());
    }
}
