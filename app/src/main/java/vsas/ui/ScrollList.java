package vsas.ui;

import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.service.ActivityLogService;
import vsas.storage.ScrollRepository;
import vsas.service.Session;
import vsas.service.ScrollEditService;
import vsas.service.ScrollDeleteService;
import vsas.service.ScrollFilterService;
import vsas.service.ScrollPreviewService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Scanner;

public class ScrollList {

    private final ScrollRepository repository;
    private final ScrollFilterService filterService;
    private Session session;
    private ActivityLogService activityLog; // US-22, may be null

    public ScrollList() {
        this(new ScrollRepository(Path.of("data", "scrolls.json")));
    }

    public ScrollList(ScrollRepository repository) {
        this.repository = repository;
        this.filterService = new ScrollFilterService(repository);
    }

    public ScrollList(ScrollRepository repository, Session session) {
        this.repository = repository;
        this.filterService = new ScrollFilterService(repository);
        this.session = session;
    }

    public ScrollList(ScrollRepository repository, Session session, ActivityLogService activityLog) {
        this(repository, session);
        this.activityLog = activityLog;
    }

    /** US-22: records a scroll action for the logged-in user. Does nothing if logging is off. */
    private void log(ActivityType type, Scroll scroll, String details) {
        if (activityLog != null && session != null && session.isLoggedIn()) {
            activityLog.record(type, session.getCurrentUser().getUsername(), scroll, details);
        }
    }

    public void showScrolls() {
        showScrolls(new Scanner(System.in));
    }

    public void showScrolls(Scanner scanner) {
        while (true) {
            List<Scroll> scrolls = repository.findAll();

            System.out.println("\n===== Available Scrolls =====");

            if (scrolls.isEmpty()) {
                System.out.println("No scrolls available.");
            }

            for (int i = 0; i < scrolls.size(); i++) {
                System.out.println(
                        (i + 1) + ". " + scrolls.get(i).getName());
            }

            int filterOption = scrolls.size() + 1;
            int backOption = scrolls.size() + 2;

            System.out.println(filterOption + ". Filter Scrolls");
            System.out.println(backOption + ". Back to Main Menu");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals(String.valueOf(backOption))) {
                return;
            }

            if (choice.equals(String.valueOf(filterOption))) {
                showFilterMenu(scanner);
                continue;
            }

            int index;

            try {
                index = Integer.parseInt(choice) - 1;
            } catch (NumberFormatException e) {
                System.out.println("Invalid option.");
                continue;
            }

            if (index < 0 || index >= scrolls.size()) {
                System.out.println("Invalid option.");
                continue;
            }

            showScrollDetails(scrolls.get(index), scanner);
        }
    }

    // US-11: Filter scrolls by four different fields.
    public void showFilterMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n===== Filter Scrolls =====");
            System.out.println("1. Filter by Uploader ID");
            System.out.println("2. Filter by Scroll ID");
            System.out.println("3. Filter by Scroll Name");
            System.out.println("4. Filter by Upload Date");
            System.out.println("5. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            List<Scroll> results;

            switch (choice) {
                case "1":
                    System.out.print("Enter uploader ID: ");
                    String uploaderId = scanner.nextLine().trim();

                    if (uploaderId.isEmpty()) {
                        System.out.println(
                                "Uploader ID cannot be empty.");
                        continue;
                    }

                    results = filterService.filterByUploaderId(
                            uploaderId);
                    break;

                case "2":
                    System.out.print("Enter scroll ID: ");
                    String scrollId = scanner.nextLine().trim();

                    if (!filterService.isValidScrollId(scrollId)) {
                        System.out.println(
                                "Invalid scroll ID format. "
                                        + "Expected S followed by 6 digits.");
                        continue;
                    }

                    results = filterService.filterByScrollId(
                            scrollId);
                    break;

                case "3":
                    System.out.print("Enter scroll name: ");
                    String name = scanner.nextLine().trim();

                    if (name.isEmpty()) {
                        System.out.println(
                                "Scroll name cannot be empty.");
                        continue;
                    }

                    results = filterService.filterByName(name);
                    break;

                case "4":
                    System.out.print(
                            "Enter upload date (YYYY-MM-DD): ");
                    String uploadDate = scanner.nextLine().trim();

                    if (!filterService.isValidUploadDate(uploadDate)) {
                        System.out.println(
                                "Invalid upload date. "
                                        + "Use YYYY-MM-DD and a valid "
                                        + "date no later than 2026.");
                        continue;
                    }

                    results = filterService.filterByUploadDate(
                            uploadDate);
                    break;

                case "5":
                    return;

                default:
                    System.out.println("Invalid option.");
                    continue;
            }

            showFilterResults(results, scanner);
        }
    }

    private void showFilterResults(
            List<Scroll> results, Scanner scanner) {

        System.out.println("\n===== Filter Results =====");

        if (results.isEmpty()) {
            System.out.println("No matching scrolls found.");
            return;
        }

        for (int i = 0; i < results.size(); i++) {
            Scroll scroll = results.get(i);

            System.out.println(
                    (i + 1) + ". " + scroll.getName());
            System.out.println(
                    "   ID: " + scroll.getScrollId());
            System.out.println(
                    "   Uploader: " + scroll.getUploaderId());
            System.out.println(
                    "   Upload Date: " + scroll.getUploadDate());
        }

        while (true) {
            System.out.println("0. Back to Filter Menu");
            System.out.print("Select a scroll: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return;
            }

            int index;

            try {
                index = Integer.parseInt(choice) - 1;
            } catch (NumberFormatException e) {
                System.out.println("Invalid option.");
                continue;
            }

            if (index < 0 || index >= results.size()) {
                System.out.println("Invalid option.");
                continue;
            }

            Scroll selected = results.get(index);

            // Make sure the scroll still exists.
            if (repository.findById(
                    selected.getScrollId()).isEmpty()) {
                System.out.println(
                        "This scroll is no longer available.");
                return;
            }

            showScrollDetails(selected, scanner);
            return;
        }
    }

    private void showScrollDetails(
            Scroll selected, Scanner scanner) {

        System.out.println("\n===== Scroll Details =====");
        System.out.println("ID: " + selected.getScrollId());
        System.out.println("Title: " + selected.getName());
        System.out.println("Uploader: " + selected.getUploaderId());
        System.out.println(
                "Upload Date: " + selected.getUploadDate());

        boolean viewing = true;

        while (viewing) {
            System.out.println("\n1. Preview Scroll");
            System.out.println("2. Download Scroll");

            if (isOwner(selected)) {
                System.out.println("3. Edit Scroll");
                System.out.println("4. Delete Scroll");
            }

            System.out.println("5. Back to Scroll List");
            System.out.print("Choose an option: ");

            String action = scanner.nextLine().trim();

            switch (action) {
                case "1":
                    previewScroll(selected);
                    break;

                case "2":
                    if (session != null && session.isLoggedIn()) {
                        System.out.print(
                                "Enter download folder "
                                        + "(press Enter for downloads): ");

                        String folder = scanner.nextLine().trim();

                        Path downloadFolder = folder.isEmpty()
                                ? Path.of("downloads")
                                : Path.of(folder);

                        downloadScroll(selected, downloadFolder);
                    } else {
                        System.out.println(
                                "Guests cannot download scrolls. "
                                        + "Please log in.");
                    }
                    break;

                case "3":
                    if (isOwner(selected)) {
                        System.out.println(
                                "\n===== Edit Scroll =====");
                        System.out.println("1. Edit Scroll Name");
                        System.out.println("2. Replace Scroll File");
                        System.out.print("Choose an option: ");

                        String editChoice =
                                scanner.nextLine().trim();

                        ScrollEditService editService =
                                new ScrollEditService(
                                        repository,
                                        Path.of("data", "files"));

                        if (editChoice.equals("1")) {
                            System.out.print(
                                    "Enter new scroll title: ");

                            String newName = scanner.nextLine();

                            boolean success =
                                    editService.editScroll(
                                            selected.getScrollId(),
                                            session.getCurrentUser()
                                                    .getIdKey(),
                                            newName);

                            if (success) {
                                log(ActivityType.EDIT, selected,
                                        "Renamed to \"" + newName + "\"");
                                System.out.println(
                                        "Scroll name updated successfully.");
                            } else {
                                System.out.println(
                                        "Unable to edit scroll name.");
                            }

                        } else if (editChoice.equals("2")) {
                            System.out.print(
                                    "Enter path to replacement file: ");

                            String newPath =
                                    scanner.nextLine().trim();

                            if (newPath.isEmpty()) {
                                System.out.println(
                                        "File path cannot be empty.");
                                break;
                            }

                            boolean success =
                                    editService.replaceScrollFile(
                                            selected.getScrollId(),
                                            session.getCurrentUser()
                                                    .getIdKey(),
                                            Path.of(newPath));

                            if (success) {
                                // US-16: a replacement file counts as a new upload.
                                repository.findById(selected.getScrollId())
                                        .ifPresent(updated -> {
                                            updated.incrementUploadCount();
                                            repository.save(updated);
                                            log(ActivityType.UPLOAD, updated,
                                                    "Replaced scroll file");
                                        });
                                System.out.println(
                                        "Scroll file replaced successfully.");
                            } else {
                                System.out.println(
                                        "Unable to replace scroll file.");
                            }
                        } else {
                            System.out.println(
                                    "Invalid edit option.");
                        }

                    } else {
                        System.out.println(
                                "You can only edit your own scrolls.");
                    }
                    break;

                case "4":
                    if (isOwner(selected)) {
                        System.out.print(
                                "Are you sure you want to delete "
                                        + "this scroll? (yes/no): ");

                        String confirmation =
                                scanner.nextLine().trim();

                        if (confirmation.equalsIgnoreCase("yes")) {
                            ScrollDeleteService deleteService =
                                    new ScrollDeleteService(
                                            repository,
                                            Path.of("data", "files"));

                            boolean success =
                                    deleteService.deleteScroll(
                                            selected.getScrollId(),
                                            session.getCurrentUser()
                                                    .getIdKey());

                            if (success) {
                                log(ActivityType.DELETE, selected,
                                        "Deleted scroll");
                                System.out.println(
                                        "Scroll deleted successfully.");
                                viewing = false;
                            } else {
                                System.out.println(
                                        "Unable to delete scroll.");
                            }
                        } else {
                            System.out.println(
                                    "Deletion cancelled.");
                        }
                    } else {
                        System.out.println(
                                "You can only delete your own scrolls.");
                    }
                    break;

                case "5":
                    viewing = false;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private boolean isOwner(Scroll scroll) {
        return session != null
                && session.isLoggedIn()
                && scroll.getUploaderId() != null
                && scroll.getUploaderId().equals(
                session.getCurrentUser().getIdKey());
    }

    void downloadScroll(Scroll scroll) {
        downloadScroll(scroll, Path.of("downloads"));
    }

    void downloadScroll(
            Scroll scroll, Path downloadFolder) {

        try {
            Path source = Path.of(scroll.getFilePath());

            if (!Files.isRegularFile(source)) {
                System.out.println("Scroll file not found.");
                return;
            }

            Files.createDirectories(downloadFolder);

            Path destination =
                    downloadFolder.resolve(source.getFileName());

            Files.copy(
                    source,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING);

            scroll.incrementDownloadCount();
            repository.save(scroll);
            log(ActivityType.DOWNLOAD, scroll, "Downloaded to " + downloadFolder);

            System.out.println(
                    "Scroll downloaded to: " + destination);

        } catch (IOException | RuntimeException e) {
            System.out.println(
                    "Unable to download this scroll.");
        }
    }

    // US-12: Preview works for any file (text or binary), logic lives in ScrollPreviewService.
    private void previewScroll(Scroll scroll) {
        System.out.println("\n===== Scroll Preview =====");
        System.out.println(new ScrollPreviewService().preview(scroll));
    }
}