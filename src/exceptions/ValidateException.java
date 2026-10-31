package exceptions;

/**
 * Exception thrown when attributes fail validation rules.
 */
public class ValidateException extends RuntimeException{
    public ValidateException(String message)
    {
        super(message);
    }

    public ValidateException(String message, Throwable cause)
    {
        super(message,cause);
    }
}
