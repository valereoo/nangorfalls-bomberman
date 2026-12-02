package nangorblast.controller;

import java.util.Objects;

/**
 * Pasangan immutable antara playerId dan InputCommand untuk antrean PlayerActionLoop (B04).
 * Pemilik modul: Anggota 4 (Valereo Jibril Al Buchori).
 */
public record PlayerCommand(int playerId, InputCommand command) {

    public PlayerCommand {
        if (playerId < 1) {
            throw new IllegalArgumentException("playerId harus >= 1, diterima: " + playerId);
        }
        Objects.requireNonNull(command, "InputCommand tidak boleh null");
    }

    public int getPlayerId() {
        return playerId;
    }

    public InputCommand getCommand() {
        return command;
    }
}
