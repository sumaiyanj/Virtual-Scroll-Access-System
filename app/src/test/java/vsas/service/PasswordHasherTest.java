package vsas.service;

import org.junit.jupiter.api.Test;
import vsas.service.PasswordHasher;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashShouldNotReturnPlainPassword() {
        String password = "Hello123!";
        String hashed = hasher.hash(password);

        assertNotEquals(password, hashed);
    }

    @Test
    void correctPasswordShouldVerify() {
        String password = "Hello123!";
        String hashed = hasher.hash(password);

        assertTrue(hasher.verify(password, hashed));
    }

    @Test
    void wrongPasswordShouldFail() {
        String hashed = hasher.hash("Hello123!");

        assertFalse(hasher.verify("Wrong123!", hashed));
    }

    @Test
    void nullPasswordShouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> hasher.hash(null));
    }

    @Test
    void nullVerificationInputShouldFail() {
        String hashed = hasher.hash("Hello123!");

        assertFalse(hasher.verify(null, hashed));
        assertFalse(hasher.verify("Hello123!", null));
    }

    @Test
    void invalidHashShouldFail() {
        assertFalse(hasher.verify("Hello123!", "invalid-hash"));
    }
}
