package nangorblast.exception;

// Exception kalau tombol keyboard atau pilihan menu yang ditekan nggak dikenali
// Bagian : Valereo
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
