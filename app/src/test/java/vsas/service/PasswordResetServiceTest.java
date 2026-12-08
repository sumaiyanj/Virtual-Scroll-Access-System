package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PasswordResetServiceTest {

    @TempDir
    Path tempDir;

    private PasswordResetService resetService;
    private UserRepository repo;
    private PasswordHasher hasher;

    @BeforeEach
    void setUp() {
        hasher = new PasswordHasher();
        repo = new UserRepository(tempDir.resolve("users.json"));

        User user = new User(
                "jane",
                hasher.hash("secret1"),
                "Jane Doe",
                "jane@example.com",
                "0400000000",
                "K1",
                UserType.USER
        );

        user.setSecurityQuestion("What is your pet's name?");
        user.setSecurityAnswerHash(hasher.hash("fluffy"));

        repo.save(user);

        resetService = new PasswordResetService(repo, hasher);
    }

    @Test
    void correctAnswerResetsPassword() {
        resetService.resetPassword(
                "jane", "fluffy", "NewPass123!"
        );

        User user = repo.findByUsername("jane").orElseThrow();

        assertTrue(hasher.verify(
                "NewPass123!", user.getPasswordHash()
        ));

        assertFalse(hasher.verify(
                "secret1", user.getPasswordHash()
        ));
    }

    @Test
    void wrongAnswerDoesNotResetPassword() {
        assertThrows(IllegalArgumentException.class,
                () -> resetService.resetPassword(
                        "jane", "wrong", "NewPass123!"
                ));

        User user = repo.findByUsername("jane").orElseThrow();

        assertTrue(hasher.verify(
                "secret1", user.getPasswordHash()
        ));
    }

    @Test
    void securityQuestionCanBeRetrieved() {
        assertEquals(
                "What is your pet's name?",
                resetService.getSecurityQuestion("jane")
        );
    }

    @Test
    void unknownUserCannotResetPassword() {
        assertThrows(IllegalArgumentException.class,
                () -> resetService.resetPassword(
                        "unknown", "fluffy", "NewPass123!"
                ));
    }
}