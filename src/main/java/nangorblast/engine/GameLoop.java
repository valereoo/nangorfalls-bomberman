package nangorblast.engine;

// Kontrak antarmuka buat semua thread loop paralel (Player, Enemy, Bomb/Map, Timer, Render)
// Bagian : Valereo
public interface GameLoop extends Runnable {

    @Override
    void run();

    default void stop() {
        // Tiap loop bisa override ini buat matiin flag berjalan biar keluar rapi
    }
}
