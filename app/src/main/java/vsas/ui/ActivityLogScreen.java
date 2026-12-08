package vsas.ui;

import vsas.model.ActivityEvent;
import vsas.model.ActivityType;
import vsas.service.ActivityLogService;

import java.util.List;
import java.util.Scanner;

/** US-22: admin-only screen for auditing logins, uploads, downloads, edits and deletes. */
public class ActivityLogScreen {

    static final int RECENT_LIMIT = 20;

    private final ActivityLogService service;

    public ActivityLogScreen(ActivityLogService service) {
        this.service = service;
    }

    public void show(Scanner scanner) {
        while (true) {
            System.out.println("\n===== Activity Log =====");
            System.out.println("1. View recent activity");
            System.out.println("2. Filter by username");
            System.out.println("3. Filter by activity type");
            System.out.println("4. Back");
            System.out.print("Choose an option: ");

            String choice = read(scanner);
            if (choice == null) {
                return;
            }
            switch (choice) {
                case "1":
                    print("Recent activity (latest " + RECENT_LIMIT + ")",
                            service.getRecent(RECENT_LIMIT));
                    break;
                case "2":
                    System.out.print("Username: ");
                    String username = read(scanner);
                    if (username == null || username.isEmpty()) {
                        System.out.println("Username cannot be empty.");
                    } else {
                        print("Activity by " + username, service.filterByUser(username));
                    }
                    break;
                case "3":
                    ActivityType type = chooseType(scanner);
                    if (type == null) {
                        System.out.println("Invalid activity type.");
                    } else {
                        print(type + " activity", service.filterByType(type));
                    }
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private ActivityType chooseType(Scanner scanner) {
        ActivityType[] types = ActivityType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i]);
        }
        System.out.print("Choose a type: ");
        String choice = read(scanner);
        try {
            int index = Integer.parseInt(choice == null ? "" : choice) - 1;
            return (index >= 0 && index < types.length) ? types[index] : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static void print(String title, List<ActivityEvent> events) {
        System.out.println("\n===== " + title + " =====");
        if (events.isEmpty()) {
            System.out.println("No activity found.");
            return;
        }
        for (ActivityEvent e : events) {
            System.out.println(e.describe());
        }
        System.out.println("(" + events.size() + " event" + (events.size() == 1 ? "" : "s") + ")");
    }

    private static String read(Scanner scanner) {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }
}
