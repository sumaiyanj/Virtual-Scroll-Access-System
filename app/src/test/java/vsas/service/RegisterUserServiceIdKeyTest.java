package vsas.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RegisterUserServiceIdKeyTest {
    @TempDir
    Path tempDir;

    private RegisterUserService service() {
        return new RegisterUserService(
                new UserRepository(tempDir.resolve("users.json")), new PasswordHasher());
    }

    @Test
    void rejectsDuplicateIdKey() {
        RegisterUserService service = service();
        service.register("user1", "Test@1234", "User One", "a@b.com", "0400000000", "K100", UserType.USER);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.register("user2", "Test@1234", "User Two", "c@d.com", "0400000001", "K100", UserType.USER));
        assertEquals("ID key already exists", e.getMessage());
    }

    @Test
    void rejectsBlankIdKey() {
        assertThrows(IllegalArgumentException.class,
                () -> service().register("user1", "Test@1234", "User One", "a@b.com", "0400000000", " ", UserType.USER));
    }
}