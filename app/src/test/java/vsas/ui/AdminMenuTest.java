package vsas.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.service.PasswordHasher;
import vsas.service.RegisterUserService;
import vsas.service.Session;
import vsas.service.UserManagementService;
import vsas.storage.UserRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class AdminMenuTest {

    @TempDir
    Path tempDir;

    private UserRepository repo;
    private Session session;
    private User admin;

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new PasswordHasher();
        repo = new UserRepository(tempDir.resolve("users.json"));
        admin = new User("admin", hasher.hash("admin123"), "Administrator", "admin@vsas.local",
                "0000000000", "ADMIN-001", UserType.ADMIN);
        repo.save(admin);
        repo.save(new User("jane", hasher.hash("Secret1!"), "Jane Doe", "jane@x.com",
                "0400000000", "K1", UserType.USER));
        session = new Session();
        session.login(admin);
    }

    private String run(String input) {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            new AdminMenu(new UserManagementService(repo,
                    new RegisterUserService(repo, new PasswordHasher()), session)).show(new Scanner(input));
        } finally {
            System.setOut(original);
        }
        return out.toString();
    }

    @Test
    void listsAllUsers() {
        String out = run("1\n0\n4\n");
        assertTrue(out.contains("All Users (2)"));
        assertTrue(out.contains("1. admin - Administrator (ADMIN)"));
        assertTrue(out.contains("2. jane - Jane Doe (USER)"));
    }

    @Test
    void showsProfileWithoutPassword() {
        String out = run("1\n2\n0\n4\n");
        assertTrue(out.contains("Full name: Jane Doe"));
        assertTrue(out.contains("Email:     jane@x.com"));
        assertTrue(out.contains("Phone:     0400000000"));
        assertTrue(out.contains("ID key:    K1"));
        assertTrue(out.contains("User type: USER"));
        assertFalse(out.toLowerCase().contains("password"));
        assertFalse(out.contains(repo.findByUsername("jane").orElseThrow().getPasswordHash()));
    }

    @Test
    void invalidChoicesShowMessage() {
        String out = run("9\n1\nabc\n7\n0\n4\n");
        assertEquals(3, out.split("Invalid option").length - 1);
    }

    @Test
    void endOfInputLeavesMenu() {
        assertTrue(run("1\n").contains("All Users"));
    }

    @Test
    void nonAdminSeesRefusalMessage() {
        session.logout();
        session.startGuest();
        assertTrue(run("1\n4\n").contains("Only admins can manage users."));
    }

    // ---------- US-14 ----------

    @Test
    void addUserCreatesGeneralUser() {
        String out = run("2\nBob Smith\nbob\nSecret1!\nbob@x.com\n0411111111\nK9\n1\n4\n");
        assertTrue(out.contains("User created: bob (USER)"));
        assertEquals(UserType.USER, repo.findByUsername("bob").orElseThrow().getType());
    }

    @Test
    void addUserShowsErrorForDuplicateIdKey() {
        String out = run("2\nBob Smith\nbob\nSecret1!\nbob@x.com\n0411111111\nK1\n1\n4\n");
        assertTrue(out.contains("ID key already exists"));
        assertTrue(repo.findByUsername("bob").isEmpty());
    }

    @Test
    void deleteUserAfterConfirming() {
        String out = run("3\n2\ny\n4\n");
        assertTrue(out.contains("Delete jane? (y/n)"));
        assertTrue(out.contains("User deleted: jane"));
        assertTrue(repo.findByUsername("jane").isEmpty());
    }

    @Test
    void deleteCancelledWhenNotConfirmed() {
        String out = run("3\n2\nn\n4\n");
        assertTrue(out.contains("Delete cancelled."));
        assertTrue(repo.findByUsername("jane").isPresent());
    }

    @Test
    void deleteWithZeroOrBadNumberDoesNothing() {
        String out = run("3\n0\n3\n9\n4\n");
        assertTrue(out.contains("Invalid option"));
        assertEquals(2, repo.findAll().size());
    }

    @Test
    void cannotDeleteOwnAccountFromMenu() {
        String out = run("3\n1\ny\n4\n");
        assertTrue(out.contains("You cannot delete your own account while logged in."));
        assertTrue(repo.findByUsername("admin").isPresent());
    }

    // ---------- US-15 ----------

    @Test
    void addUserAsAdminType() {
        String out = run("2\nBig Boss\nboss\nSecret1!\nboss@x.com\n0422222222\nK7\n2\n4\n");
        assertTrue(out.contains("User type (1 = General user, 2 = Admin)"));
        assertTrue(out.contains("User created: boss (ADMIN)"));
        assertEquals(UserType.ADMIN, repo.findByUsername("boss").orElseThrow().getType());
    }

    @Test
    void invalidTypeDoesNotCreateUser() {
        String out = run("2\nBig Boss\nboss\nSecret1!\nboss@x.com\n0422222222\nK7\n3\n4\n");
        assertTrue(out.contains("Invalid user type. User not created."));
        assertTrue(repo.findByUsername("boss").isEmpty());
    }

    @Test
    void parseTypeMapsChoices() {
        assertEquals(UserType.USER, AdminMenu.parseType("1"));
        assertEquals(UserType.ADMIN, AdminMenu.parseType("2"));
        assertNull(AdminMenu.parseType("0"));
        assertNull(AdminMenu.parseType(null));
    }
}
