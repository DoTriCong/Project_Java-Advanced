package exception;

public class PCNotAvailableException extends BusinessLogicException {
    public PCNotAvailableException(String message) {
        super(message);
    }
    public PCNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

