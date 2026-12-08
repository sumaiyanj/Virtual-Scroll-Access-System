package vsas.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.service.DefaultAdminService;
import vsas.service.PasswordHasher;
import vsas.storage.UserRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Drives the menu with typed input and checks what it prints. */
class MainMenuTest {

    @TempDir
    Path tempDir;

    private String run(String input) {
        UserRepository repo = new UserRepository(tempDir.resolve("users.json"));
        new DefaultAdminService(repo, new PasswordHasher()).createDefaultAdminIfMissing();

        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            MainMenu menu = new MainMenu(new Scanner(input), repo);
            menu.showMainMenu();
            assertFalse(menu.getSession().isLoggedIn());
            assertFalse(menu.getSession().isGuest());
        } finally {
            System.setOut(original);
        }
        return out.toString();
    }

    @Test
    void exitOption() {
        assertTrue(run("4\n").contains("Goodbye!"));
    }

    @Test
    void invalidOptionShowsMessage() {
        assertTrue(run("9\n4\n").contains("Invalid option"));
    }

    @Test
    void adminCanLogInAndOut() {
        String out = run("2\nadmin\nadmin123\n8\n4\n");
        assertTrue(out.contains("Welcome, Administrator!"));
        assertTrue(out.contains("User Type: ADMIN"));
        assertTrue(out.contains("Logged out."));
    }

    @Test
    void wrongPasswordStaysOnMainMenu() {
        String out = run("2\nadmin\nwrong\n4\n");
        assertTrue(out.contains("Login failed: Invalid username or password."));
        assertFalse(out.contains("VSAS Library"));
    }

    @Test
    void newlyRegisteredUserCanLogIn() {
        String out = run("1\nJane Doe\njane\nSecret123!\njane@x.com\n0400000000\nK1\nWhat is your pet's name?\nBuddy\n"
                + "2\njane\nSecret123!\n5\n4\n");
        assertTrue(out.contains("Registration successful!"));
        assertTrue(out.contains("Welcome, Jane Doe!"));
        assertTrue(out.contains("User Type: USER"));
    }

    @Test
    void guestSeesGuestTypeAndCannotUpload() {
        String out = run("3\n3\n4\n4\n");
        assertTrue(out.contains("Welcome, Guest!"));
        assertTrue(out.contains("User Type: GUEST"));
        assertTrue(out.contains("Guests cannot upload scrolls."));
    }
}
