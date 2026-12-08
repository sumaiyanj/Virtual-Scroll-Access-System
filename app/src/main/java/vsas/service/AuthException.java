package vsas.service;

/** Thrown when a login attempt fails. The message is safe to show to the user. */
public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
