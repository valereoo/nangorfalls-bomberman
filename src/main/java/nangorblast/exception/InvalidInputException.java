package nangorblast.exception;

/**
 * Checked exception yang dilempar saat input keyboard atau pilihan menu tidak dikenali (F09.1.2).
 * Pemilik modul: Anggota 4 (Valereo Jibril Al Buchori).
 */
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
