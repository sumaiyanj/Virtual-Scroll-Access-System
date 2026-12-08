package vsas.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.service.DefaultAdminService;
import vsas.service.PasswordHasher;
import vsas.storage.UserRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Checks the User Management option in MainMenu is only shown to admins. */
class MainMenuAdminTest {

    @TempDir
    Path tempDir;

    private String run(String input) {
        PasswordHasher hasher = new PasswordHasher();
        UserRepository repo = new UserRepository(tempDir.resolve("users.json"));
        new DefaultAdminService(repo, hasher).createDefaultAdminIfMissing();
        repo.save(new User("jane", hasher.hash("Secret1!"), "Jane Doe", "jane@x.com",
                "0400000000", "K1", UserType.USER));

        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            new MainMenu(new Scanner(input), repo).showMainMenu();
        } finally {
            System.setOut(original);
        }
        return out.toString();
    }

    @Test
    void adminSeesAndOpensUserManagement() {
        String out = run("2\nadmin\nadmin123\n5\n1\n0\n4\n8\n4\n");
        assertTrue(out.contains("5. User Management"));
        assertTrue(out.contains("All Users (2)"));
    }

    @Test
    void generalUserDoesNotSeeUserManagement() {
        String out = run("2\njane\nSecret1!\n6\n5\n4\n");

        assertFalse(out.contains("User Management"));
        assertTrue(out.contains("Invalid option"));
        assertTrue(out.contains("Logged out."));

    }

    @Test
    void guestDoesNotSeeUserManagement() {
        String out = run("3\n5\n4\n4\n");
        assertFalse(out.contains("User Management"));
        assertTrue(out.contains("Invalid option"));
    }
}
