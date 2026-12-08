package vsas.ui;

import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.model.User;
import vsas.service.ActivityLogService;
import vsas.service.ScrollService;

import java.nio.file.Path;
import java.util.Scanner;

public class UploadScreen {

    private final ScrollService service;
    private final ActivityLogService activityLog; // US-22, may be null

    public UploadScreen(ScrollService service) {
        this(service, null);
    }

    public UploadScreen(ScrollService service, ActivityLogService activityLog) {
        this.service = service;
        this.activityLog = activityLog;
    }

    public void show(Scanner scanner, User user) {
        System.out.println("\n===== Upload Scroll =====");
        System.out.print("Scroll name: ");
        String name = scanner.nextLine();
        System.out.print("Path to file: ");
        String path = scanner.nextLine().trim()
                .replace("\\ ", " ")
                .replace("'", "")
                .replace("\"", "");
        try {
            Scroll scroll = service.upload(name, Path.of(path), user);
            if (activityLog != null) {
                activityLog.record(ActivityType.UPLOAD, user.getUsername(), scroll, "Uploaded new scroll");
            }
            System.out.println("Uploaded successfully. Scroll ID: " + scroll.getScrollId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Upload failed: " + e.getMessage());
        }
    }
}