package vsas.service;

/** Thrown when someone tries to do something their user type isn't allowed to do. */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
