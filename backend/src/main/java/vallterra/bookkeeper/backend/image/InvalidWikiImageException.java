package vallterra.bookkeeper.backend.image;

public class InvalidWikiImageException extends RuntimeException {

    public InvalidWikiImageException(String message) {
        super(message);
    }

    public InvalidWikiImageException(String message, Throwable cause) {
        super(message, cause);
    }

}
