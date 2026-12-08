package vsas.ui;

import vsas.model.ActivityType;
import vsas.service.ActivityLogService;
import vsas.service.AdminStatsService;
import vsas.storage.ActivityLogRepository;
import vsas.service.LoginService;
import vsas.service.RegisterUserService;
import vsas.service.PasswordHasher;
import vsas.service.PasswordResetService;
import vsas.service.Session;
import vsas.service.UserManagementService;
import vsas.storage.UserRepository;
import java.nio.file.Path;
import vsas.storage.ScrollRepository;
import vsas.service.IdGenerator;
import vsas.service.ScrollService;
import vsas.model.User;

import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner;
    private final Session session;
    private final UserRepository userRepository;
    private final RegisterUserService registerService;
    private final LoginService loginService;
    private final PasswordResetService passwordResetService;
    private final UserManagementService userManagementService;
    private final ActivityLogService activityLog; // US-22

    public MainMenu() {
        this(new Scanner(System.in), new UserRepository(Path.of("data", "users.json")));
    }

    public MainMenu(Scanner scanner) {
        this(scanner, new UserRepository(Path.of("data", "users.json")));
    }

    /** One repository for the whole menu, so a new registration can log in straight away. */
    public MainMenu(Scanner scanner, UserRepository userRepository) {
        this(scanner, userRepository, new ActivityLogService(
                new ActivityLogRepository(Path.of("data", "activity_log.json"))));
    }

    /** Lets tests pass in their own activity log (e.g. one stored in a temp folder). */
    public MainMenu(Scanner scanner, UserRepository userRepository, ActivityLogService activityLog) {
        this.activityLog = activityLog;
        PasswordHasher hasher = new PasswordHasher();
        this.scanner = scanner;
        this.session = new Session();
        this.userRepository = userRepository;
        this.registerService = new RegisterUserService(userRepository, hasher);
        this.loginService = new LoginService(userRepository, hasher);
        this.passwordResetService = new PasswordResetService(userRepository, hasher);
        this.userManagementService = new UserManagementService(userRepository, registerService, session);
    }

    public void showMainMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n===== Virtual Scroll Access System =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Continue as Guest");
            System.out.println("4. Exit");
            System.out.println("5. Reset Password");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    new Register(registerService).showRegister(scanner);
                    break;

                case "2":
                    if (new Login(loginService, session, activityLog).showLogin(scanner)) {
                        openUserMenu();
                    }
                    break;

                case "3":
                    session.startGuest();
                    openUserMenu();
                    break;

                case "4":
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                case "5":
                    System.out.print("Username: ");
                    String username = scanner.nextLine();

                    try {
                        String question = passwordResetService.getSecurityQuestion(username);
                        System.out.println("Security Question: " + question);

                        System.out.print("Security Answer: ");
                        String answer = scanner.nextLine();

                        System.out.print("New Password: ");
                        String newPassword = scanner.nextLine();

                        passwordResetService.resetPassword(username, answer, newPassword);
                        System.out.println("Password reset successful!");

                    } catch (IllegalArgumentException e) {
                        System.out.println("Password reset failed: " + e.getMessage());
                    }
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /** Shows the menu for whoever is in the session, then clears the session on logout. */
    private void openUserMenu() {
        showUserMenu(session.getDisplayName(), session.getUserType().name());
        session.logout();
    }

    public Session getSession() {
        return session;
    }

    public void showUserMenu(String name, String userType) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n===== VSAS Library =====");
            System.out.println("Welcome, " +
                    (session.isLoggedIn()
                            ? session.getCurrentUser().getFullName()
                            : name) + "!");
            System.out.println("User Type: " + userType);

            System.out.println("\n1. View Scrolls");
            System.out.println("2. Search Scrolls");
            System.out.println("3. Upload Scroll");

            if (session.isLoggedIn()) {
                System.out.println("4. Update Profile");
            }

            if (session.isAdmin()) {
                System.out.println("5. User Management");
                System.out.println("6. Scroll Statistics");
                System.out.println("7. Activity Log");
            }

            int logoutOption;

            if (session.isAdmin()) {
                logoutOption = 8;
            } else if (session.isLoggedIn()) {
                logoutOption = 5;
            } else {
                logoutOption = 4;
            }

            System.out.println(logoutOption + ". Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            if (choice.equals(String.valueOf(logoutOption))) {
                if (session.isLoggedIn() && activityLog != null) {
                    activityLog.record(
                            ActivityType.LOGOUT,
                            session.getCurrentUser().getUsername(),
                            "Logged out"
                    );
                }

                System.out.println("Logged out.");
                loggedIn = false;
                continue;
            }

            switch (choice) {
                case "1":
                    ScrollList scrollList = new ScrollList(
                            new ScrollRepository(Path.of("data", "scrolls.json")),
                            session,
                            activityLog
                    );
                    scrollList.showScrolls(scanner);
                    break;

                case "2":
                    ScrollList searchList = new ScrollList(
                            new ScrollRepository(Path.of("data", "scrolls.json")),
                            session,
                            activityLog
                    );

                    searchList.showFilterMenu(scanner);
                    break;
                case "3":
                    if (userType.equalsIgnoreCase("Guest")) {
                        System.out.println("Guests cannot upload scrolls. Please log in.");
                    } else {
                       ScrollService scrollService = new ScrollService(
                                new ScrollRepository(Path.of("data", "scrolls.json")),
                                new IdGenerator(),
                                Path.of("data", "files")
                        );
                        new UploadScreen(scrollService, activityLog).show(scanner, session.getCurrentUser());
                    }
                    break;


                case "5":
                    if (session.isAdmin()) {
                        new AdminMenu(userManagementService).show(scanner);
                    } else {
                        System.out.println("Invalid option. Please try again.");
                    }
                    break;

                case "6": // US-16
                    if (session.isAdmin()) {
                        new ScrollStatsScreen(new AdminStatsService(
                                new ScrollRepository(Path.of("data", "scrolls.json")),
                                activityLog)).show(scanner);
                    } else {
                        System.out.println("Invalid option. Please try again.");
                    }
                    break;

                case "7": // US-22
                    if (session.isAdmin()) {
                        new ActivityLogScreen(activityLog).show(scanner);
                    } else {
                        System.out.println("Invalid option. Please try again.");
                    }
                    break;

                case "4": // US-06 Update Profile
                    if (session.isLoggedIn()) {
                        String username = session.getCurrentUser().getUsername();

                        // Use the same repository as LoginService
                        new UpdateProfileScreen(userRepository)
                                .show(scanner, username);

                        // Refresh the logged-in user's information
                        User updatedUser = userRepository
                                .findByUsername(username)
                                .orElse(null);

                        if (updatedUser != null) {
                            session.login(updatedUser);
                        }

                    } else {
                        System.out.println("Please log in to update your profile.");
                    }
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}