package vsas.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Files;
import java.nio.file.Path;

public class RegisterUserServiceTest {

    @Test
    void registerShouldCreateUser() throws Exception {
        // Create a temporary file for testing
        Path file = Files.createTempFile("users-test", ".json");

        try {
            // Set up the repository and registration service
            UserRepository repository = new UserRepository(file);
            PasswordHasher hasher = new PasswordHasher();
            RegisterUserService service =
                    new RegisterUserService(repository, hasher);

            // Register a new user
            User user = service.register(
                    "testuser",
                    "Password123!",
                    "Test User",
                    "test@example.com",
                    "0400000000",
                    "ID123",
                    UserType.values()[0]
            );

            // Check that registration worked
            assertEquals("testuser", user.getUsername());
            assertNotEquals("Password123!", user.getPasswordHash());
            assertTrue(repository.findByUsername("testuser").isPresent());

        } finally {
            Files.deleteIfExists(file);
        }
    }


    @Test
    void registerShouldRejectDuplicateUsername() throws Exception {
        Path file = Files.createTempFile("users-test", ".json");

        try {
            UserRepository repository = new UserRepository(file);
            PasswordHasher hasher = new PasswordHasher();
            RegisterUserService service =
                    new RegisterUserService(repository, hasher);

            // Register the first user
            service.register(
                    "testuser", "Password123!", "Test User",
                    "test@example.com", "0400000000",
                    "ID123", UserType.values()[0]
            );

            // Try registering the same username again
            assertThrows(IllegalArgumentException.class, () -> {
                service.register(
                        "testuser", "AnotherPassword123!", "Another User",
                        "another@example.com", "0411111111",
                        "ID456", UserType.values()[0]
                );
            });

        } finally {
            Files.deleteIfExists(file);
        }
    }


    @Test
    void registerShouldRejectEmptyCredentials() throws Exception {
        Path file = Files.createTempFile("users-test", ".json");

        try {
            UserRepository repository = new UserRepository(file);
            PasswordHasher hasher = new PasswordHasher();
            RegisterUserService service =
                    new RegisterUserService(repository, hasher);

            // Reject an empty username
            assertThrows(IllegalArgumentException.class, () -> {
                service.register(
                        "", "Password123!", "Test User",
                        "test@example.com", "0400000000",
                        "ID123", UserType.values()[0]
                );
            });

            // Reject an empty password
            assertThrows(IllegalArgumentException.class, () -> {
                service.register(
                        "testuser", "", "Test User",
                        "test@example.com", "0400000000",
                        "ID123", UserType.values()[0]
                );
            });

        } finally {
            Files.deleteIfExists(file);
        }
    }




}