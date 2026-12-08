package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.UserRepository;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserManagementServiceTest {

    @TempDir
    Path tempDir;

    private UserRepository repo;
    private Session session;
    private UserManagementService service;
    private User admin;
    private User jane;

    @BeforeEach
    void setUp() {
        repo = new UserRepository(tempDir.resolve("users.json"));
        admin = new User("admin", "hash", "Administrator", "admin@vsas.local",
                "0000000000", "ADMIN-001", UserType.ADMIN);
        jane = new User("jane", "hash", "Jane Doe", "jane@x.com",
                "0400000000", "K1", UserType.USER);
        repo.save(jane);
        repo.save(admin);
        session = new Session();
        service = new UserManagementService(repo,
                new RegisterUserService(repo, new PasswordHasher()), session);
    }

    // ---------- US-13: view users ----------

    @Test
    void adminSeesAllUsersSortedByUsername() {
        session.login(admin);
        List<User> users = service.listUsers();
        assertEquals(2, users.size());
        assertEquals("admin", users.get(0).getUsername());
        assertEquals("jane", users.get(1).getUsername());
    }

    @Test
    void adminCanViewAProfile() {
        session.login(admin);
        User profile = service.getUser("jane");
        assertEquals("Jane Doe", profile.getFullName());
        assertEquals("jane@x.com", profile.getEmail());
        assertEquals("0400000000", profile.getPhone());
        assertEquals("K1", profile.getIdKey());
        assertEquals(UserType.USER, profile.getType());
    }

    @Test
    void viewingUnknownUserFails() {
        session.login(admin);
        assertThrows(IllegalArgumentException.class, () -> service.getUser("nobody"));
    }

    @Test
    void generalUserIsRefused() {
        session.login(jane);
        assertThrows(AccessDeniedException.class, () -> service.listUsers());
        assertThrows(AccessDeniedException.class, () -> service.getUser("admin"));
    }

    @Test
    void guestIsRefused() {
        session.startGuest();
        assertThrows(AccessDeniedException.class, () -> service.listUsers());
    }

    @Test
    void nobodyLoggedInIsRefused() {
        AccessDeniedException e = assertThrows(AccessDeniedException.class, () -> service.listUsers());
        assertEquals("Only admins can manage users.", e.getMessage());
    }

    // ---------- US-14: add and delete users ----------

    @Test
    void adminCreatesGeneralUserWhoCanLogIn() {
        session.login(admin);
        User created = service.createUser("bob", "Secret1!", "Bob Smith", "bob@x.com", "0411111111", "K9");
        assertEquals(UserType.USER, created.getType());
        assertNotEquals("Secret1!", created.getPasswordHash());
        assertTrue(repo.findByUsername("bob").isPresent());
        assertEquals("bob", new LoginService(repo, new PasswordHasher()).login("bob", "Secret1!").getUsername());
    }

    @Test
    void createRejectsDuplicateUsername() {
        session.login(admin);
        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("jane", "Secret1!", "Other", "o@x.com", "0400", "K5"));
    }

    @Test
    void createRejectsDuplicateIdKey() {
        session.login(admin);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.createUser("bob", "Secret1!", "Bob", "bob@x.com", "0400", "K1"));
        assertEquals("ID key already exists", e.getMessage());
    }

    @Test
    void createRejectsBlankFields() {
        session.login(admin);
        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("bob", "Secret1!", "", "bob@x.com", "0400", "K9"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("bob", "Secret1!", "Bob", "bob@x.com", "0400", null));
        assertTrue(repo.findByUsername("bob").isEmpty());
    }

    @Test
    void nonAdminCannotCreate() {
        session.login(jane);
        assertThrows(AccessDeniedException.class,
                () -> service.createUser("bob", "Secret1!", "Bob", "bob@x.com", "0400", "K9"));
    }

    @Test
    void adminDeletesUserAndItStaysDeletedAfterRestart() {
        session.login(admin);
        User deleted = service.deleteUser("jane");
        assertEquals("jane", deleted.getUsername());
        assertTrue(repo.findByUsername("jane").isEmpty());
        // A new repository reads the same file, like restarting the app.
        assertTrue(new UserRepository(tempDir.resolve("users.json")).findByUsername("jane").isEmpty());
    }

    @Test
    void deleteUnknownUserFails() {
        session.login(admin);
        assertThrows(IllegalArgumentException.class, () -> service.deleteUser("nobody"));
    }

    @Test
    void adminCannotDeleteThemselves() {
        session.login(admin);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.deleteUser("admin"));
        assertEquals("You cannot delete your own account while logged in.", e.getMessage());
        assertTrue(repo.findByUsername("admin").isPresent());
    }

    @Test
    void nonAdminCannotDelete() {
        session.login(jane);
        assertThrows(AccessDeniedException.class, () -> service.deleteUser("admin"));
        assertTrue(repo.findByUsername("admin").isPresent());
    }

    // ---------- US-15: choose user type ----------

    @Test
    void adminCreatesAnotherAdmin() {
        session.login(admin);
        User created = service.createUser("boss", "Secret1!", "Big Boss", "boss@x.com",
                "0422222222", "K7", UserType.ADMIN);
        assertEquals(UserType.ADMIN, created.getType());

        // The new admin can log in and manage users too.
        Session bossSession = new Session();
        bossSession.login(new LoginService(repo, new PasswordHasher()).login("boss", "Secret1!"));
        assertTrue(bossSession.isAdmin());
        assertEquals(3, new UserManagementService(repo,
                new RegisterUserService(repo, new PasswordHasher()), bossSession).listUsers().size());
    }

    @Test
    void adminCreatesGeneralUserWithExplicitType() {
        session.login(admin);
        assertEquals(UserType.USER, service.createUser("bob", "Secret1!", "Bob", "bob@x.com",
                "0400", "K9", UserType.USER).getType());
    }

    @Test
    void cannotCreateGuestOrNullType() {
        session.login(admin);
        assertThrows(IllegalArgumentException.class, () -> service.createUser(
                "bob", "Secret1!", "Bob", "bob@x.com", "0400", "K9", UserType.GUEST));
        assertThrows(IllegalArgumentException.class, () -> service.createUser(
                "bob", "Secret1!", "Bob", "bob@x.com", "0400", "K9", null));
        assertTrue(repo.findByUsername("bob").isEmpty());
    }

    @Test
    void generalUserCannotCreateAdmin() {
        session.login(jane);
        assertThrows(AccessDeniedException.class, () -> service.createUser(
                "boss", "Secret1!", "Boss", "boss@x.com", "0400", "K7", UserType.ADMIN));
        assertTrue(repo.findByUsername("boss").isEmpty());
    }
}
