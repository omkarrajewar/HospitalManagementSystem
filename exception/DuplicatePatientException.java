package exception;

/** Thrown when attempting to insert a patient with an ID that already exists. */
public class DuplicatePatientException extends Exception {
    public DuplicatePatientException(String message) {
        super(message);
    }
}
