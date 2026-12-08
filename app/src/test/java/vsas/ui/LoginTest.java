package vsas.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.User;
import vsas.model.UserType;
import vsas.service.LoginService;
import vsas.service.PasswordHasher;
import vsas.service.Session;
import vsas.storage.UserRepository;

import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest {

    @TempDir
    Path tempDir;

    private Login login;
    private Session session;

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new PasswordHasher();
        UserRepository repo = new UserRepository(tempDir.resolve("users.json"));
        repo.save(new User("jane", hasher.hash("secret1"), "Jane Doe",
                "jane@x.com", "0400000000", "K1", UserType.USER));
        session = new Session();
        login = new Login(new LoginService(repo, hasher), session);
    }

    @Test
    void correctDetailsLogInToSession() {
        assertTrue(login.showLogin(new Scanner("jane\nsecret1\n")));
        assertEquals("jane", session.getCurrentUser().getUsername());
    }

    @Test
    void wrongDetailsLeaveSessionEmpty() {
        assertFalse(login.showLogin(new Scanner("jane\nwrong\n")));
        assertFalse(session.isLoggedIn());
    }

    @Test
    void emptyDetailsAreRejected() {
        assertFalse(login.showLogin(new Scanner("\n\n")));
        assertFalse(session.isLoggedIn());
    }
}
