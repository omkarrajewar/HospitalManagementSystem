package exception;

/** Thrown when an age value fails validation rules (e.g. negative or unrealistic). */
public class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}
