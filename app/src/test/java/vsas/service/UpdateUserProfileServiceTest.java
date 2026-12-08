package vsas.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

// 1. creates a temporary user database
//2. registers a sample user in the repository
//3. updates the user's name, email, and phone number
//4. checks that the updated information was saved correctly

public class UpdateUserProfileServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void testUpdateProfileSuccessfully() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        User user = new User(
                "jane",
                "hashedPassword",
                "Jane Doe",
                "jane@email.com",
                "0412345678",
                "ID001",
                UserType.USER
        );

        repository.save(user);

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.updateProfile(
                "jane",
                "Jane Smith",
                "janesmith@email.com",
                "0498765432"
        );

        assertTrue(result);

        User updated = repository.findByUsername("jane")
                .orElseThrow();

        assertEquals("Jane Smith", updated.getFullName());
        assertEquals("janesmith@email.com", updated.getEmail());
        assertEquals("0498765432", updated.getPhone());
    }
    @Test
    void testUpdateNonexistentUser() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.updateProfile(
                "unknown",
                "New Name",
                "new@email.com",
                "0412345678"
        );

        assertFalse(result);
    }
    //1. creates existing user
    //2. attempts to update the profile w/an empty full name
    //3. confirms the update is rejected
    //4. confirms the original profile information remains unchanged

    @Test
    void testUpdateProfileWithEmptyFields() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        User user = new User(
                "jane",
                "hashedPassword",
                "Jane Doe",
                "jane@email.com",
                "0412345678",
                "ID001",
                UserType.USER
        );

        repository.save(user);

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.updateProfile(
                "jane",
                "",
                "new@email.com",
                "0498765432"
        );

        assertFalse(result);

        User unchanged = repository.findByUsername("jane")
                .orElseThrow();

        assertEquals("Jane Doe", unchanged.getFullName());
        assertEquals("jane@email.com", unchanged.getEmail());
        assertEquals("0412345678", unchanged.getPhone());
    }


    // US-06: Test successful password change
    @Test
    void testChangePasswordSuccessfully() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        PasswordHasher hasher = new PasswordHasher();

        User user = new User(
                "jane",
                hasher.hash("OldPass123!"),
                "Jane Doe",
                "jane@email.com",
                "0412345678",
                "ID001",
                UserType.USER
        );

        repository.save(user);

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.changePassword(
                "jane", "OldPass123!", "NewPass123!"
        );

        assertTrue(result);

        User updated = repository.findByUsername("jane")
                .orElseThrow();

        // New password works
        assertTrue(hasher.verify(
                "NewPass123!", updated.getPasswordHash()
        ));

        // Old password no longer works
        assertFalse(hasher.verify(
                "OldPass123!", updated.getPasswordHash()
        ));

        // Personal information remains unchanged
        assertEquals("Jane Doe", updated.getFullName());
        assertEquals("jane@email.com", updated.getEmail());
        assertEquals("0412345678", updated.getPhone());
    }

    // US-06: Reject incorrect current password
    @Test
    void testChangePasswordWithWrongCurrentPassword() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        PasswordHasher hasher = new PasswordHasher();

        User user = new User(
                "jane",
                hasher.hash("OldPass123!"),
                "Jane Doe",
                "jane@email.com",
                "0412345678",
                "ID001",
                UserType.USER
        );

        repository.save(user);

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.changePassword(
                "jane", "WrongPass123!", "NewPass123!"
        );

        assertFalse(result);

        // Original password must still work
        assertTrue(hasher.verify(
                "OldPass123!", user.getPasswordHash()
        ));
    }

    // US-06: Reject invalid new password
    @Test
    void testChangePasswordWithInvalidNewPassword() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        PasswordHasher hasher = new PasswordHasher();

        User user = new User(
                "jane",
                hasher.hash("OldPass123!"),
                "Jane Doe",
                "jane@email.com",
                "0412345678",
                "ID001",
                UserType.USER
        );

        repository.save(user);

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.changePassword(
                "jane", "OldPass123!", "123"
        );

        assertFalse(result);

        // Password remains unchanged
        assertTrue(hasher.verify(
                "OldPass123!", user.getPasswordHash()
        ));
    }

    // US-06: Prevent reusing the same password
    @Test
    void testChangePasswordWithSamePassword() {
        UserRepository repository =
                new UserRepository(tempDir.resolve("users.json"));

        PasswordHasher hasher = new PasswordHasher();

        User user = new User(
                "jane",
                hasher.hash("OldPass123!"),
                "Jane Doe",
                "jane@email.com",
                "0412345678",
                "ID001",
                UserType.USER
        );

        repository.save(user);

        UpdateUserProfileService service =
                new UpdateUserProfileService(repository);

        boolean result = service.changePassword(
                "jane", "OldPass123!", "OldPass123!"
        );

        assertFalse(result);

        // Original password remains valid
        assertTrue(hasher.verify(
                "OldPass123!", user.getPasswordHash()
        ));
    }

}