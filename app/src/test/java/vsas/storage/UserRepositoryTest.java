package vsas.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {
    @TempDir
    Path tempDir;

    private User user(String username, String idKey) {
        return new User(username, "hash", "Full Name", "a@b.com", "0400000000", idKey, UserType.USER);
    }

    private UserRepository repo() {
        return new UserRepository(tempDir.resolve("data/users.json"));
    }

    @Test
    void startsEmptyWhenFileMissing() {
        assertTrue(repo().findAll().isEmpty());
    }

    @Test
    void savedUserCanBeFoundByUsernameAndIdKey() {
        UserRepository repo = repo();
        repo.save(user("testuser", "K1"));
        assertTrue(repo.findByUsername("testuser").isPresent());
        assertTrue(repo.findByIdKey("K1").isPresent());
        assertTrue(repo.findByUsername("nobody").isEmpty());
    }

    @Test
    void dataPersistsAfterReload() {
        repo().save(user("testuser", "K1"));
        User loaded = repo().findByUsername("testuser").orElseThrow();
        assertEquals("K1", loaded.getIdKey());
        assertEquals(UserType.USER, loaded.getType());
        assertEquals("Full Name", loaded.getFullName());
        assertEquals("a@b.com", loaded.getEmail());
        assertEquals("0400000000", loaded.getPhone());
        assertEquals("hash", loaded.getPasswordHash());
    }

    @Test
    void savingSameUsernameReplacesUser() {
        UserRepository repo = repo();
        repo.save(user("testuser", "K1"));
        repo.save(user("testuser", "K2"));
        assertEquals(1, repo.findAll().size());
        assertEquals("K2", repo.findByUsername("testuser").orElseThrow().getIdKey());
    }

    @Test
    void deleteRemovesUserAndPersists() {
        repo().save(user("testuser", "K1"));
        UserRepository repo = repo();
        assertTrue(repo.delete("testuser"));
        assertFalse(repo.delete("testuser"));
        assertTrue(repo().findAll().isEmpty());
    }
}