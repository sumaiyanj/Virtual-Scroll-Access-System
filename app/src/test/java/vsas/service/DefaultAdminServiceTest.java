package vsas.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DefaultAdminServiceTest {

    @TempDir
    Path tempDir;

    private final PasswordHasher hasher = new PasswordHasher();

    private UserRepository newRepo() {
        return new UserRepository(tempDir.resolve("users.json"));
    }

    @Test
    void createsAdminOnFirstRun() {
        UserRepository repo = newRepo();
        assertTrue(new DefaultAdminService(repo, hasher).createDefaultAdminIfMissing());

        User admin = repo.findByUsername(DefaultAdminService.USERNAME).orElseThrow();
        assertEquals(UserType.ADMIN, admin.getType());
        assertNotEquals(DefaultAdminService.PASSWORD, admin.getPasswordHash());
    }

    @Test
    void defaultAdminCanLogIn() {
        UserRepository repo = newRepo();
        new DefaultAdminService(repo, hasher).createDefaultAdminIfMissing();

        User admin = new LoginService(repo, hasher)
                .login(DefaultAdminService.USERNAME, DefaultAdminService.PASSWORD);
        assertEquals(UserType.ADMIN, admin.getType());
    }

    @Test
    void doesNotCreateSecondAdminAfterRestart() {
        assertTrue(new DefaultAdminService(newRepo(), hasher).createDefaultAdminIfMissing());

        // A new repository reads the same file, like restarting the app.
        UserRepository afterRestart = newRepo();
        assertFalse(new DefaultAdminService(afterRestart, hasher).createDefaultAdminIfMissing());
        long admins = afterRestart.findAll().stream()
                .filter(u -> u.getType() == UserType.ADMIN).count();
        assertEquals(1, admins);
    }

    @Test
    void skipsWhenAnotherAdminAlreadyExists() {
        UserRepository repo = newRepo();
        repo.save(new User("boss", hasher.hash("pw"), "Big Boss",
                "boss@x.com", "0400000001", "K2", UserType.ADMIN));

        assertFalse(new DefaultAdminService(repo, hasher).createDefaultAdminIfMissing());
        assertTrue(repo.findByUsername(DefaultAdminService.USERNAME).isEmpty());
    }
}
