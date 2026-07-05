package exception;

/** Thrown when a patient cannot be located by ID or search criteria. */
public class PatientNotFoundException extends Exception {
    public PatientNotFoundException(String message) {
        super(message);
    }
}
