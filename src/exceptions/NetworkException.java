package exceptions;

/**
 * Exception thrown when business rules are violated.
 */
public class NetworkException extends RuntimeException{
    public NetworkException(String message)
    {
        super(message);
    }

    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
