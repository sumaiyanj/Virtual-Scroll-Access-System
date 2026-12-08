package vsas.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.service.ActivityLogService;
import vsas.service.AdminStatsService;
import vsas.storage.ActivityLogRepository;
import vsas.storage.ScrollRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** US-22: admin Activity Log screen, and deleted scrolls on the stats screen. */
class ActivityLogScreenTest {

    @TempDir
    Path tempDir;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream original;
    private ActivityLogService log;

    @BeforeEach
    void setUp() {
        original = System.out;
        System.setOut(new PrintStream(out));
        log = new ActivityLogService(new ActivityLogRepository(tempDir.resolve("log.json")));
    }

    @AfterEach
    void tearDown() {
        System.setOut(original);
    }

    private static Scanner input(String... lines) {
        return new Scanner(String.join("\n", lines) + "\n");
    }

    @Test
    void showsRecentActivity() {
        log.record(ActivityType.LOGIN, "amy", "Logged in");
        new ActivityLogScreen(log).show(input("1", "4"));

        String text = out.toString();
        assertTrue(text.contains("LOGIN"));
        assertTrue(text.contains("amy"));
        assertTrue(text.contains("(1 event)"));
    }

    @Test
    void showsNoActivity() {
        new ActivityLogScreen(log).show(input("1", "4"));
        assertTrue(out.toString().contains("No activity found."));
    }

    @Test
    void filtersByUser() {
        log.record(ActivityType.LOGIN, "amy", "a");
        log.record(ActivityType.LOGIN, "bob", "b");
        new ActivityLogScreen(log).show(input("2", "bob", "2", "", "4"));

        String text = out.toString();
        assertTrue(text.contains("Activity by bob"));
        assertTrue(text.contains("(1 event)"));
        assertTrue(text.contains("Username cannot be empty."));
    }

    @Test
    void filtersByType() {
        log.record(ActivityType.LOGIN, "amy", "a");
        log.record(ActivityType.LOGOUT, "amy", "b");
        log.record(ActivityType.LOGOUT, "bob", "c");
        int logoutNumber = ActivityType.LOGOUT.ordinal() + 1;
        new ActivityLogScreen(log).show(input("3", String.valueOf(logoutNumber), "3", "99", "3", "abc", "4"));

        String text = out.toString();
        assertTrue(text.contains("LOGOUT activity"));
        assertTrue(text.contains("(2 events)"));
        assertTrue(text.contains("Invalid activity type."));
    }

    @Test
    void handlesInvalidOptionAndEndOfInput() {
        new ActivityLogScreen(log).show(input("9"));
        assertTrue(out.toString().contains("Invalid option. Please try again."));
    }

    @Test
    void statsScreenMarksDeletedScrollsFromTheLog() {
        ScrollRepository scrolls = new ScrollRepository(tempDir.resolve("scrolls.json"));
        Scroll gone = new Scroll("S000002", "Gone", "u", "2026-10-20", "g.txt");
        log.record(ActivityType.UPLOAD, "amy", gone, "Uploaded");
        log.record(ActivityType.DELETE, "amy", gone, "Deleted");

        new ScrollStatsScreen(new AdminStatsService(scrolls, log)).show(new Scanner(""));
        String text = out.toString();

        assertTrue(text.contains("Gone"));
        assertTrue(text.contains("Deleted"));
    }
}
