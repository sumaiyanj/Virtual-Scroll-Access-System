
package vsas.ui;

import vsas.service.Session;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrollListDownloadTest {

    @TempDir
    Path tempDir;

    @Test
    void downloadCopiesFileAndIncrementsCount() throws Exception {
        Path source = tempDir.resolve("test-scroll.txt");
        Files.writeString(source, "Hello VSAS");

        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Scroll scroll = new Scroll(
                "1",
                "Test Scroll",
                "user1",
                "2026-10-21",
                source.toString()
        );

        repository.save(scroll);

        ScrollList scrollList = new ScrollList(repository);
        Path downloadFolder = tempDir.resolve("downloads");
        Path downloaded = downloadFolder.resolve("test-scroll.txt");

        scrollList.downloadScroll(scroll, downloadFolder);

        assertTrue(Files.exists(downloaded));
        assertEquals("Hello VSAS", Files.readString(downloaded));
        assertEquals(1, scroll.getDownloadCount());

        ScrollRepository reloaded =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        assertEquals(
                1,
                reloaded.findById("1")
                        .orElseThrow()
                        .getDownloadCount()
        );
    }

    @Test
    void guestCannotDownloadScroll() throws Exception {
        Path source = tempDir.resolve("guest-test.txt");
        Files.writeString(source, "Private download test");

        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Scroll scroll = new Scroll(
                "2",
                "Guest Test",
                "user1",
                "2026-10-21",
                source.toString()
        );

        repository.save(scroll);

        Session session = new Session();
        session.startGuest();

        ScrollList scrollList = new ScrollList(repository, session);

        // Select scroll, attempt download, return to list,
        // then select option 3 to return to main menu.
        scrollList.showScrolls(
                new Scanner("1\n2\n5\n3\n")
        );

        assertEquals(0, scroll.getDownloadCount());

        ScrollRepository reloaded =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        assertEquals(
                0,
                reloaded.findById("2")
                        .orElseThrow()
                        .getDownloadCount()
        );
    }

    @Test
    void missingFileDoesNotIncreaseDownloadCount() {
        Path missingFile = tempDir.resolve("missing.txt");

        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Scroll scroll = new Scroll(
                "3",
                "Missing Scroll",
                "user1",
                "2026-10-21",
                missingFile.toString()
        );

        repository.save(scroll);

        ScrollList scrollList = new ScrollList(repository);
        Path downloadFolder = tempDir.resolve("downloads");

        scrollList.downloadScroll(scroll, downloadFolder);

        assertEquals(0, scroll.getDownloadCount());
        assertFalse(
                Files.exists(downloadFolder.resolve("missing.txt"))
        );

        ScrollRepository reloaded =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        assertEquals(
                0,
                reloaded.findById("3")
                        .orElseThrow()
                        .getDownloadCount()
        );
    }
}
