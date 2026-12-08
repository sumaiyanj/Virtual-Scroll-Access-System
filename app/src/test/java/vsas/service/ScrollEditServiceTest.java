package vsas.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;
import vsas.storage.ScrollRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrollEditServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void ownerCanEditScroll() {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Scroll scroll = new Scroll(
                "1",
                "Original Title",
                "user1",
                "2026-10-21",
                "scroll.txt"
        );

        repository.save(scroll);

        ScrollEditService service = new ScrollEditService(repository);

        boolean result = service.editScroll(
                "1",
                "user1",
                "Updated Title"
        );

        assertTrue(result);
        assertEquals("Updated Title", repository.findById("1")
                .orElseThrow().getName());
    }

    @Test
    void otherUserCannotEditScroll() {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        Scroll scroll = new Scroll(
                "2",
                "Original Title",
                "user1",
                "2026-10-21",
                "scroll.txt"
        );

        repository.save(scroll);

        ScrollEditService service = new ScrollEditService(repository);

        boolean result = service.editScroll(
                "2",
                "user2",
                "Changed Title"
        );

        assertFalse(result);
        assertEquals("Original Title", repository.findById("2")
                .orElseThrow().getName());
    }

    @Test
    void ownerCanReplaceScrollFile() throws IOException {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("replace-scrolls.json"));

        Path fileStore = tempDir.resolve("files");
        Files.createDirectories(fileStore);

        Path oldFile = fileStore.resolve("old.txt");
        Files.writeString(oldFile, "Original contents");

        Path newFile = tempDir.resolve("replacement.txt");
        Files.writeString(newFile, "Updated contents");

        Scroll scroll = new Scroll(
                "S001", "Demo Scroll", "user1",
                "2026-10-22", oldFile.toString()
        );
        repository.save(scroll);

        ScrollEditService service =
                new ScrollEditService(repository, fileStore);

        assertTrue(service.replaceScrollFile("S001", "user1", newFile));

        Scroll updated = repository.findById("S001").orElseThrow();

        assertEquals("Updated contents",
                Files.readString(Path.of(updated.getFilePath())));
        assertFalse(Files.exists(oldFile));
        assertTrue(Files.exists(newFile));
    }

    @Test
    void otherUserCannotReplaceScrollFile() throws IOException {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("unauthorized-scrolls.json"));

        Path fileStore = tempDir.resolve("files");
        Files.createDirectories(fileStore);

        Path oldFile = fileStore.resolve("private.txt");
        Files.writeString(oldFile, "Private contents");

        Path newFile = tempDir.resolve("replacement.txt");
        Files.writeString(newFile, "Changed contents");

        Scroll scroll = new Scroll(
                "S002", "Private Scroll", "user1",
                "2026-10-22", oldFile.toString()
        );
        repository.save(scroll);

        ScrollEditService service =
                new ScrollEditService(repository, fileStore);

        assertFalse(service.replaceScrollFile("S002", "user2", newFile));

        assertEquals("Private contents", Files.readString(oldFile));
        assertEquals(oldFile.toString(),
                repository.findById("S002").orElseThrow().getFilePath());
    }

}