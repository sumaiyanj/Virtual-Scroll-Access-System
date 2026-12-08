package vsas.ui;

import vsas.model.User;
import vsas.model.UserType;
import vsas.service.AccessDeniedException;
import vsas.service.UserManagementService;

import java.util.List;
import java.util.Scanner;

/** User Management screen. Only reachable by admins (see MainMenu). */
public class AdminMenu {

    private final UserManagementService service;

    public AdminMenu(UserManagementService service) {
        this.service = service;
    }

    public void show(Scanner scanner) {
        while (true) {
            System.out.println("\n===== User Management =====");
            System.out.println("1. View all users");
            System.out.println("2. Add user");
            System.out.println("3. Delete user");
            System.out.println("4. Back");
            System.out.print("Choose an option: ");

            String choice = read(scanner);
            if (choice == null) {
                return;
            }
            try {
                switch (choice) {
                    case "1":
                        viewUsers(scanner);
                        break;
                    case "2":
                        addUser(scanner);
                        break;
                    case "3":
                        deleteUser(scanner);
                        break;
                    case "4":
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (AccessDeniedException | IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void viewUsers(Scanner scanner) {
        while (true) {
            List<User> users = service.listUsers();
            printUserList(users);
            System.out.print("Enter a number to view a profile, or 0 to go back: ");

            String choice = read(scanner);
            if (choice == null || choice.equals("0")) {
                return;
            }
            User selected = pick(users, choice);
            if (selected == null) {
                System.out.println("Invalid option. Please try again.");
            } else {
                printProfile(service.getUser(selected.getUsername()));
            }
        }
    }

    private void addUser(Scanner scanner) {
        System.out.println("\n===== Add User =====");
        System.out.print("Full Name: ");
        String fullName = orEmpty(read(scanner));
        System.out.print("Username: ");
        String username = orEmpty(read(scanner));
        String password = orEmpty(PasswordInput.read(scanner, "Password: "));
        System.out.print("Email: ");
        String email = orEmpty(read(scanner));
        System.out.print("Phone Number: ");
        String phone = orEmpty(read(scanner));
        System.out.print("Unique ID Key: ");
        String idKey = orEmpty(read(scanner));
        System.out.print("User type (1 = General user, 2 = Admin): ");
        UserType type = parseType(read(scanner));
        if (type == null) {
            System.out.println("Invalid user type. User not created.");
            return;
        }

        User created = service.createUser(username, password, fullName, email, phone, idKey, type);
        System.out.println("User created: " + created.getUsername() + " (" + created.getType() + ")");
    }

    private void deleteUser(Scanner scanner) {
        List<User> users = service.listUsers();
        printUserList(users);
        System.out.print("Enter the number of the user to delete, or 0 to cancel: ");

        String choice = read(scanner);
        if (choice == null || choice.equals("0")) {
            return;
        }
        User selected = pick(users, choice);
        if (selected == null) {
            System.out.println("Invalid option. Please try again.");
            return;
        }

        System.out.print("Delete " + selected.getUsername() + "? (y/n): ");
        String confirm = read(scanner);
        if (confirm != null && confirm.equalsIgnoreCase("y")) {
            service.deleteUser(selected.getUsername());
            System.out.println("User deleted: " + selected.getUsername());
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    /** "1" means a general user, "2" means an admin; anything else is invalid. */
    static UserType parseType(String choice) {
        if ("1".equals(choice)) {
            return UserType.USER;
        }
        if ("2".equals(choice)) {
            return UserType.ADMIN;
        }
        return null;
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    static void printUserList(List<User> users) {
        System.out.println("\n===== All Users (" + users.size() + ") =====");
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            System.out.println((i + 1) + ". " + u.getUsername()
                    + " - " + u.getFullName() + " (" + u.getType() + ")");
        }
    }

    /** Shows profile details. The password hash is never shown. */
    static void printProfile(User user) {
        System.out.println("\n===== User Profile =====");
        System.out.println("Full name: " + user.getFullName());
        System.out.println("Username:  " + user.getUsername());
        System.out.println("Email:     " + user.getEmail());
        System.out.println("Phone:     " + user.getPhone());
        System.out.println("ID key:    " + user.getIdKey());
        System.out.println("User type: " + user.getType());
    }

    /** Turns "1", "2", ... into a user from the list, or null if invalid. */
    static User pick(List<User> users, String choice) {
        try {
            int index = Integer.parseInt(choice.trim()) - 1;
            return (index >= 0 && index < users.size()) ? users.get(index) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Reads a line, or returns null when input has run out. */
    static String read(Scanner scanner) {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }
}
