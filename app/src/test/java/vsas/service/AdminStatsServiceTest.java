package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.storage.ActivityLogRepository;
import vsas.storage.ScrollRepository;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** US-16: admin scroll statistics tests. */
class AdminStatsServiceTest {

    @TempDir
    Path tempDir;

    private ScrollRepository scrolls;
    private ActivityLogService log;
    private AdminStatsService stats;

    @BeforeEach
    void setUp() {
        scrolls = new ScrollRepository(tempDir.resolve("scrolls.json"));
        log = new ActivityLogService(new ActivityLogRepository(tempDir.resolve("log.json")));
        stats = new AdminStatsService(scrolls, log);
    }

    private Scroll scroll(String id, String name, int downloads) {
        Scroll s = new Scroll(id, name, "uploader", "2026-10-20", "f.txt");
        for (int i = 0; i < downloads; i++) {
            s.incrementDownloadCount();
        }
        scrolls.save(s);
        return s;
    }

    @Test
    void emptyLibraryHasNoStats() {
        assertTrue(stats.getScrollStats().isEmpty());
        assertEquals(0, stats.getTotalUploads());
        assertEquals(0, stats.getTotalDownloads());
        assertTrue(stats.getMostDownloaded().isEmpty());
    }

    @Test
    void showsCountsForCurrentScrolls() {
        scroll("S000001", "Ice", 2);

        ScrollStats s = stats.getScrollStats().get(0);
        assertEquals("S000001", s.scrollId());
        assertEquals("Ice", s.name());
        assertEquals(1, s.uploads());
        assertEquals(2, s.downloads());
        assertFalse(s.deleted());
    }

    @Test
    void replacedFileCountsAsAnotherUpload() {
        Scroll s = scroll("S000001", "Ice", 0);
        s.incrementUploadCount();
        scrolls.save(s);

        assertEquals(2, stats.getScrollStats().get(0).uploads());
    }

    @Test
    void sortsByDownloadsThenUploadsThenName() {
        scroll("S000001", "beta", 1);
        scroll("S000002", "Alpha", 1);
        scroll("S000003", "Most", 5);
        Scroll twoUploads = scroll("S000004", "Zeta", 1);
        twoUploads.incrementUploadCount();
        scrolls.save(twoUploads);

        List<ScrollStats> list = stats.getScrollStats();
        assertEquals("Most", list.get(0).name());
        assertEquals("Zeta", list.get(1).name());
        assertEquals("Alpha", list.get(2).name());
        assertEquals("beta", list.get(3).name());
    }

    @Test
    void totalsAndMostDownloaded() {
        scroll("S000001", "Ice", 2);
        scroll("S000002", "Fire", 3);

        assertEquals(2, stats.getTotalUploads());
        assertEquals(5, stats.getTotalDownloads());
        assertEquals("Fire", stats.getMostDownloaded().orElseThrow().name());
    }

    @Test
    void mostDownloadedIsEmptyWhenNothingDownloaded() {
        scroll("S000001", "Ice", 0);
        assertTrue(stats.getMostDownloaded().isEmpty());
    }

    @Test
    void deletedScrollsKeepTheirHistoryFromTheLog() {
        Scroll gone = new Scroll("S999999", "Old Name", "uploader", "2026-10-20", "f.txt");
        log.record(ActivityType.UPLOAD, "amy", gone, "Uploaded");
        log.record(ActivityType.DOWNLOAD, "bob", gone, "Downloaded");
        log.record(ActivityType.DOWNLOAD, "cat", gone, "Downloaded");
        gone.setName("Lost Scroll");
        log.record(ActivityType.EDIT, "amy", gone, "Renamed");
        log.record(ActivityType.DELETE, "amy", gone, "Deleted");
        log.record(ActivityType.LOGIN, "amy", "not a scroll event");
        scroll("S000001", "Ice", 0);

        List<ScrollStats> list = stats.getScrollStats();
        assertEquals(2, list.size());
        ScrollStats deleted = list.get(0);
        assertEquals("S999999", deleted.scrollId());
        assertEquals("Lost Scroll", deleted.name());
        assertEquals(1, deleted.uploads());
        assertEquals(2, deleted.downloads());
        assertTrue(deleted.deleted());
    }

    @Test
    void currentScrollsAreNotCountedTwiceFromTheLog() {
        Scroll s = scroll("S000001", "Ice", 1);
        log.record(ActivityType.DOWNLOAD, "bob", s, "Downloaded");

        assertEquals(1, stats.getScrollStats().size());
    }

    @Test
    void worksWithoutAnActivityLog() {
        scroll("S000001", "Ice", 1);
        AdminStatsService noLog = new AdminStatsService(scrolls, null);
        assertEquals(1, noLog.getScrollStats().size());
    }
}
