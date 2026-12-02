package nangorblast.engine;

/**
 * Kontrak antarmuka untuk seluruh thread loop paralel permainan (ISP & DIP).
 * Implementasi: PlayerActionLoop, EnemyLoop, BombMapLoop, TimerLoop, RenderLoop.
 * Pemilik modul: Anggota 4 (Valereo Jibril Al Buchori).
 */
public interface GameLoop extends Runnable {

    @Override
    void run();

    default void stop() {
        // Implementasi konkret dapat menandai flag berhenti untuk keluar bersih dari loop
    }
}
