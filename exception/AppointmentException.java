package exception;

/** Thrown for invalid appointment operations, e.g. double-booking a doctor. */
public class AppointmentException extends Exception {
    public AppointmentException(String message) {
        super(message);
    }
}
