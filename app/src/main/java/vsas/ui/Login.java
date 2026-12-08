package vsas.ui;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import vsas.model.ActivityType;
import vsas.model.User;
import vsas.service.ActivityLogService;
import vsas.service.AuthException;
import vsas.service.LoginService;
import vsas.service.Session;

import java.util.Scanner;

public class Login {

    private final LoginService loginService;
    private final Session session;
    private final ActivityLogService activityLog; // US-22, may be null

    public Login(LoginService loginService, Session session) {
        this(loginService, session, null);
    }

    public Login(LoginService loginService, Session session, ActivityLogService activityLog) {
        this.loginService = loginService;
        this.session = session;
        this.activityLog = activityLog;
    }

    /** @return true if the user logged in successfully */
    public boolean showLogin(Scanner scanner) {
        System.out.println("\n===== Login =====");

        System.out.print("Username: ");
        String username = scanner.nextLine();

        String password;

        java.io.Console console = System.console();

        if (console != null) {
            char[] passwordChars = console.readPassword("Password: ");
            if (passwordChars == null) {
                return false;
            }
            password = new String(passwordChars);
            java.util.Arrays.fill(passwordChars, '\0');
        } else {
            System.out.print("Password: ");
            password = scanner.nextLine();
        }

        try {
            User user = loginService.login(username, password);
            session.login(user);
            if (activityLog != null) {
                activityLog.record(ActivityType.LOGIN, user.getUsername(), "Logged in");
            }
            System.out.println("Login successful! Welcome, " + user.getFullName() + ".");
            return true;
        } catch (AuthException e) {
            if (activityLog != null) {
                activityLog.record(ActivityType.LOGIN_FAILED, username, e.getMessage());
            }
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }
}
