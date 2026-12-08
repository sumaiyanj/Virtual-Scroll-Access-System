package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.ActivityEvent;
import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.storage.ActivityLogRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** US-22: activity log tests. */
class ActivityLogServiceTest {

    @TempDir
    Path tempDir;

    private Path logFile;
    private ActivityLogService service;
    private final Clock fixedClock =
            Clock.fixed(Instant.parse("2026-10-29T02:05:12Z"), ZoneId.of("Australia/Sydney"));
    private final Scroll scroll =
            new Scroll("S123456", "Fire Spells", "id-amy", "2026-10-20", "data/files/fire.txt");

    @BeforeEach
    void setUp() {
        logFile = tempDir.resolve("activity_log.json");
        service = new ActivityLogService(new ActivityLogRepository(logFile), fixedClock);
    }

    @Test
    void recordsLoginWithTimestampAndNoScroll() {
        ActivityEvent e = service.record(ActivityType.LOGIN, "amy", "Logged in");

        assertEquals("2026-10-29 13:05:12", e.getTimestamp());
        assertEquals(ActivityType.LOGIN, e.getType());
        assertEquals("amy", e.getUsername());
        assertNull(e.getScrollId());
        assertNull(e.getScrollName());
        assertEquals("Logged in", e.getDetails());
    }

    @Test
    void recordsScrollIdAndNameForScrollEvents() {
        ActivityEvent e = service.record(ActivityType.DOWNLOAD, "bob", scroll, "Downloaded");

        assertEquals("S123456", e.getScrollId());
        assertEquals("Fire Spells", e.getScrollName());
    }

    @Test
    void handlesNullScroll() {
        ActivityEvent e = service.record(ActivityType.DELETE, "bob", (Scroll) null, "x");
        assertNull(e.getScrollId());
    }

    @Test
    void eventsArePersistedAndReloaded() {
        service.record(ActivityType.LOGIN, "amy", "Logged in");
        service.record(ActivityType.UPLOAD, "amy", scroll, "Uploaded");

        ActivityLogService reloaded = new ActivityLogService(new ActivityLogRepository(logFile));
        List<ActivityEvent> all = reloaded.getAll();

        assertTrue(Files.exists(logFile));
        assertEquals(2, all.size());
        assertEquals(ActivityType.UPLOAD, all.get(0).getType());
        assertEquals("Fire Spells", all.get(0).getScrollName());
    }

    @Test
    void getAllReturnsNewestFirst() {
        service.record(ActivityType.LOGIN, "amy", "1");
        service.record(ActivityType.UPLOAD, "amy", scroll, "2");
        service.record(ActivityType.LOGOUT, "amy", "3");

        List<ActivityEvent> all = service.getAll();
        assertEquals("3", all.get(0).getDetails());
        assertEquals("1", all.get(2).getDetails());
    }

    @Test
    void getRecentLimitsResults() {
        for (int i = 0; i < 5; i++) {
            service.record(ActivityType.LOGIN, "amy", "event " + i);
        }
        List<ActivityEvent> recent = service.getRecent(2);
        assertEquals(2, recent.size());
        assertEquals("event 4", recent.get(0).getDetails());
        assertEquals(5, service.getRecent(50).size());
        assertTrue(service.getRecent(-1).isEmpty());
    }

    @Test
    void filterByUserIsCaseInsensitive() {
        service.record(ActivityType.LOGIN, "Amy", "a");
        service.record(ActivityType.LOGIN, "bob", "b");
        service.record(ActivityType.LOGIN, null, "unknown");

        List<ActivityEvent> result = service.filterByUser(" amy ");
        assertEquals(1, result.size());
        assertEquals("Amy", result.get(0).getUsername());
    }

    @Test
    void filterByTypeReturnsOnlyThatType() {
        service.record(ActivityType.LOGIN, "amy", "a");
        service.record(ActivityType.DOWNLOAD, "amy", scroll, "b");
        service.record(ActivityType.DOWNLOAD, "bob", scroll, "c");

        assertEquals(2, service.filterByType(ActivityType.DOWNLOAD).size());
        assertTrue(service.filterByType(ActivityType.DELETE).isEmpty());
    }

    @Test
    void forScrollReturnsEventsOldestFirst() {
        service.record(ActivityType.UPLOAD, "amy", scroll, "first");
        service.record(ActivityType.LOGIN, "bob", "not about a scroll");
        service.record(ActivityType.DOWNLOAD, "bob", scroll, "second");

        List<ActivityEvent> events = service.forScroll("S123456");
        assertEquals(2, events.size());
        assertEquals("first", events.get(0).getDetails());
    }

    @Test
    void writeFailureDoesNotCrashTheApp() throws Exception {
        Path blocked = tempDir.resolve("blocked.json");
        ActivityLogService broken = new ActivityLogService(new ActivityLogRepository(blocked));
        Files.createDirectories(blocked); // a folder with the log's name, so writing the file fails

        assertDoesNotThrow(() -> broken.record(ActivityType.LOGIN, "amy", "x"));
    }

    @Test
    void describeShowsReadableLine() {
        String line = service.record(ActivityType.DOWNLOAD, "bob", scroll, "Downloaded").describe();
        assertTrue(line.startsWith("2026-10-29 13:05:12"));
        assertTrue(line.contains("DOWNLOAD"));
        assertTrue(line.contains("bob"));
        assertTrue(line.contains("S123456 \"Fire Spells\""));
        assertTrue(line.contains("- Downloaded"));
    }

    @Test
    void describeHandlesMissingValues() {
        ActivityEvent e = new ActivityEvent("t", ActivityType.LOGIN_FAILED, " ", "S1", null, null);
        String line = e.describe();
        assertTrue(line.contains("(unknown)"));
        assertTrue(line.contains("S1"));
        assertFalse(line.contains("\""));
        assertFalse(line.contains(" - "));
    }
}
