package nangorblast.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import nangorblast.model.common.GameObject;

/**
 * Wadah generic yang thread-safe buat nyimpen objek aktif di map
 * (kayak enemy, bomb, explosion, sama power-up) biar aman diakses banyak thread.
 */
public class Registry<T extends GameObject> {
    private final List<T> items = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();

    // Tambah objek baru ke registry (skip kalau null atau udah ada)
    public void add(T item) {
        if (item == null) {
            return;
        }
        lock.lock();
        try {
            if (!items.contains(item)) {
                items.add(item);
            }
        } finally {
            lock.unlock();
        }
    }

    // Hapus objek tertentu dari registry
    public void remove(T item) {
        if (item == null) {
            return;
        }
        lock.lock();
        try {
            items.remove(item);
        } finally {
            lock.unlock();
        }
    }

    // Ambil salinan snapshot objek yang masih aktif supaya aman di-loop di thread lain
    public List<T> activeItems() {
        lock.lock();
        try {
            List<T> snapshot = new ArrayList<>();
            for (T item : items) {
                if (item.isActive()) {
                    snapshot.add(item);
                }
            }
            return Collections.unmodifiableList(snapshot);
        } finally {
            lock.unlock();
        }
    }

    // Bersihkan objek yang sudah mati / tidak aktif dari list
    public void cleanInactive() {
        lock.lock();
        try {
            items.removeIf(item -> !item.isActive());
        } finally {
            lock.unlock();
        }
    }

    // Kosongkan isi registry (berguna pas restart game)
    public void clear() {
        lock.lock();
        try {
            items.clear();
        } finally {
            lock.unlock();
        }
    }

    // Total item yang masih tersimpan di dalam registry
    public int size() {
        lock.lock();
        try {
            return items.size();
        } finally {
            lock.unlock();
        }
    }
}
