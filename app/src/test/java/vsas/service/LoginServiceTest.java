package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {

    @TempDir
    Path tempDir;

    private LoginService loginService;

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new PasswordHasher();
        UserRepository repo = new UserRepository(tempDir.resolve("users.json"));
        repo.save(new User("jane", hasher.hash("secret1"), "Jane Doe",
                "jane@x.com", "0400000000", "K1", UserType.USER));
        loginService = new LoginService(repo, hasher);
    }

    @Test
    void correctPasswordReturnsUser() {
        User user = loginService.login("jane", "secret1");
        assertEquals("jane", user.getUsername());
        assertEquals(UserType.USER, user.getType());
    }

    @Test
    void wrongPasswordIsRejected() {
        AuthException e = assertThrows(AuthException.class,
                () -> loginService.login("jane", "wrong"));
        assertEquals("Invalid username or password.", e.getMessage());
    }

    @Test
    void unknownUserGetsSameMessageAsWrongPassword() {
        AuthException e = assertThrows(AuthException.class,
                () -> loginService.login("nobody", "secret1"));
        assertEquals("Invalid username or password.", e.getMessage());
    }

    @Test
    void emptyFieldsAreRejected() {
        assertThrows(AuthException.class, () -> loginService.login("", "secret1"));
        assertThrows(AuthException.class, () -> loginService.login("jane", "   "));
        assertThrows(AuthException.class, () -> loginService.login(null, null));
    }

    // US-20: Account locks after 3 failed login attempts
    @Test
    void accountLocksAfterThreeFailedAttempts() {

        // First incorrect password -> login rejected
        assertThrows(AuthException.class,
                () -> loginService.login("jane", "wrong1"));

        // Second incorrect password -> login rejected
        assertThrows(AuthException.class,
                () -> loginService.login("jane", "wrong2"));

        // Third incorrect password -> account locked
        AuthException exception = assertThrows(
                AuthException.class,
                () -> loginService.login("jane", "wrong3")
        );

        // Verify account is locked
        assertEquals(
                "Account is locked. Please reset your password.",
                exception.getMessage()
        );

        // Even the correct password after lockout-> still rejected
        assertThrows(AuthException.class,
                () -> loginService.login("jane", "secret1"));
    }

    // US-20: Successful login resets failed attempts
    @Test
    void successfulLoginResetsFailedAttempts() {

        // First incorrect password
        assertThrows(AuthException.class,
                () -> loginService.login("jane", "wrong1"));

        // Second incorrect password
        assertThrows(AuthException.class,
                () -> loginService.login("jane", "wrong2"));

        // Correct password before account locks
        User user = loginService.login("jane", "secret1");

        // Verify failed attempts reset to zero
        assertEquals(0, user.getFailedLoginAttempts());

        // Verify account is not locked
        assertFalse(user.isAccountLocked());

        // Another incorrect password should not lock account
        assertThrows(AuthException.class,
                () -> loginService.login("jane", "wrong3"));

        assertEquals(1, user.getFailedLoginAttempts());
        assertFalse(user.isAccountLocked());
    }

    // US-20: Account lockout persists after restarting
    @Test
    void accountLockoutPersistsAfterRestart() {

        // Lock the account with three incorrect passwords
        for (int i = 0; i < 3; i++) {
            assertThrows(AuthException.class,
                    () -> loginService.login("jane", "wrong"));
        }

        // Simulate restarting the application
        UserRepository reloadedRepo =
                new UserRepository(tempDir.resolve("users.json"));

        LoginService restartedLoginService =
                new LoginService(reloadedRepo, new PasswordHasher());

        // Even the correct password must be rejected
        AuthException exception = assertThrows(
                AuthException.class,
                () -> restartedLoginService.login("jane", "secret1")
        );

        assertEquals(
                "Account is locked. Please reset your password.",
                exception.getMessage()
        );

        // Verify the locked state was saved
        User savedUser = reloadedRepo.findByUsername("jane").orElseThrow();

        assertTrue(savedUser.isAccountLocked());
        assertEquals(3, savedUser.getFailedLoginAttempts());
    }
}
