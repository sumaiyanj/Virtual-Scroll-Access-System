
package vsas.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrollDeleteServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void ownerCanDeleteScroll() throws IOException {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));


        Path fileStore = tempDir.resolve("files");
        Files.createDirectories(fileStore);


        Path scrollFile = fileStore.resolve("scroll.txt");
        Files.writeString(scrollFile, "My test scroll content");

        Scroll scroll = new Scroll(
                "1",
                "My Scroll",
                "user1",
                "2026-10-21",
                scrollFile.toString()
        );

        repository.save(scroll);

        ScrollDeleteService service =
                new ScrollDeleteService(repository, fileStore);

        boolean result = service.deleteScroll("1", "user1");

        assertTrue(result);
        assertTrue(repository.findById("1").isEmpty());
        assertFalse(Files.exists(scrollFile));
    }

    @Test
    void otherUserCannotDeleteScroll() throws IOException {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Path fileStore = tempDir.resolve("files");
        Files.createDirectories(fileStore);

        Path scrollFile = fileStore.resolve("scroll.txt");
        Files.writeString(scrollFile, "Private scroll content");

        Scroll scroll = new Scroll(
                "2",
                "Someone Else's Scroll",
                "user1",
                "2026-10-21",
                scrollFile.toString()
        );

        repository.save(scroll);

        ScrollDeleteService service =
                new ScrollDeleteService(repository, fileStore);

        boolean result = service.deleteScroll("2", "user2");

        assertFalse(result);
        assertTrue(repository.findById("2").isPresent());
        assertTrue(Files.exists(scrollFile));
    }

    @Test
    void cannotDeleteNonexistentScroll() {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Path fileStore = tempDir.resolve("files");

        ScrollDeleteService service =
                new ScrollDeleteService(repository, fileStore);

        boolean result = service.deleteScroll("999", "user1");

        assertFalse(result);
    }
}
