package vsas.ui;

import vsas.service.AdminStatsService;
import vsas.service.ScrollStats;

import java.util.List;
import java.util.Scanner;

/** US-16: admin-only screen showing upload/download counts for every scroll. */
public class ScrollStatsScreen {

    private final AdminStatsService service;

    public ScrollStatsScreen(AdminStatsService service) {
        this.service = service;
    }

    public void show(Scanner scanner) {
        List<ScrollStats> stats = service.getScrollStats();

        System.out.println("\n===== Scroll Statistics =====");
        if (stats.isEmpty()) {
            System.out.println("No scrolls have been uploaded yet.");
        } else {
            System.out.println(String.format("%-10s %-30s %8s %10s  %s",
                    "Scroll ID", "Name", "Uploads", "Downloads", "Status"));
            System.out.println("-".repeat(72));
            for (ScrollStats s : stats) {
                System.out.println(String.format("%-10s %-30s %8d %10d  %s",
                        s.scrollId(), shorten(s.name(), 30), s.uploads(), s.downloads(),
                        s.deleted() ? "Deleted" : "Available"));
            }
            System.out.println("-".repeat(72));

            int totalUploads = stats.stream().mapToInt(ScrollStats::uploads).sum();
            int totalDownloads = stats.stream().mapToInt(ScrollStats::downloads).sum();
            System.out.println("Total: " + stats.size() + " scrolls, "
                    + totalUploads + " uploads, " + totalDownloads + " downloads");
            service.getMostDownloaded().ifPresent(top -> System.out.println(
                    "Most downloaded: " + top.name() + " (" + top.downloads() + ")"));
        }

        System.out.print("\nPress Enter to go back.");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    static String shorten(String text, int max) {
        if (text == null) {
            return "(unnamed)";
        }
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
