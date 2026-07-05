package exception;

/** Thrown when a doctor cannot be located by ID or search criteria. */
public class DoctorNotFoundException extends Exception {
    public DoctorNotFoundException(String message) {
        super(message);
    }
}
