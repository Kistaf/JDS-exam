package exceptions;

/**
 * Thrown when no target was found an entities daily goal
 */
public class MissingTargetException extends RuntimeException {
    public MissingTargetException(String message) {
        super(message);
    }
}
