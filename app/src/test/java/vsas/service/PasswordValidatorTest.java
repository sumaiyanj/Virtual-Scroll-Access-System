package vsas.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordValidatorTest {

    @Test
    void validPasswordShouldPass() {
        assertTrue(PasswordValidator.validate("Hello123!"));
    }

    @Test
    void shortPasswordShouldFail() {
        assertFalse(PasswordValidator.validate("Hi1!"));
    }

    @Test
    void longPasswordShouldFail() {
        assertFalse(PasswordValidator.validate("HelloWorld12345!"));
    }

    @Test
    void missingUppercaseShouldFail() {
        assertFalse(PasswordValidator.validate("hello123!"));
    }

    @Test
    void missingLowercaseShouldFail() {
        assertFalse(PasswordValidator.validate("HELLO123!"));
    }

    @Test
    void missingNumberShouldFail() {
        assertFalse(PasswordValidator.validate("HelloWorld!"));
    }

    @Test
    void missingSpecialCharacterShouldFail() {
        assertFalse(PasswordValidator.validate("Hello1234"));
    }

    @Test
    void nullPasswordShouldFail() {
        assertFalse(PasswordValidator.validate(null));
    }
    @Test
    void missingUppercaseShouldShowError() {
        assertEquals(
                "Password must contain an uppercase letter.",
                PasswordValidator.getValidationError("hello123!")
        );
    }

    @Test
    void shortPasswordShouldShowError() {
        assertEquals(
                "Password must be between 8 and 14 characters.",
                PasswordValidator.getValidationError("Hi1!")
        );
    }

    @Test
    void validPasswordShouldHaveNoError() {
        assertNull(
                PasswordValidator.getValidationError("Hello123!")
        );
    }

}