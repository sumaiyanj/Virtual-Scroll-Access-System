package vsas.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrollRepositoryTest {
    @TempDir
    Path tempDir;

    private Scroll scroll(String id, String name) {
        return new Scroll(id, name, "K1", "2026-10-14", "files/" + id + ".bin");
    }

    private ScrollRepository repo() {
        return new ScrollRepository(tempDir.resolve("data/scrolls.json"));
    }

    @Test
    void startsEmptyWhenFileMissing() {
        assertTrue(repo().findAll().isEmpty());
    }

    @Test
    void savedScrollCanBeFoundByIdAndName() {
        ScrollRepository repo = repo();
        repo.save(scroll("S1", "Ancient Wisdom"));
        assertTrue(repo.findById("S1").isPresent());
        assertTrue(repo.findByName("Ancient Wisdom").isPresent());
        assertTrue(repo.findById("S2").isEmpty());
    }

    @Test
    void dataPersistsAfterReload() {
        repo().save(scroll("S1", "Ancient Wisdom"));
        Scroll loaded = repo().findById("S1").orElseThrow();
        assertEquals("Ancient Wisdom", loaded.getName());
        assertEquals("K1", loaded.getUploaderId());
        assertEquals("2026-10-14", loaded.getUploadDate());
        assertEquals("files/S1.bin", loaded.getFilePath());
        assertEquals(0, loaded.getDownloadCount());
    }

    @Test
    void savingSameIdReplacesScroll() {
        ScrollRepository repo = repo();
        repo.save(scroll("S1", "Old"));
        repo.save(scroll("S1", "New"));
        assertEquals(1, repo.findAll().size());
        assertEquals("New", repo.findById("S1").orElseThrow().getName());
    }

    @Test
    void deleteRemovesScrollAndPersists() {
        repo().save(scroll("S1", "Ancient Wisdom"));
        ScrollRepository repo = repo();
        assertTrue(repo.delete("S1"));
        assertFalse(repo.delete("S1"));
        assertTrue(repo().findAll().isEmpty());
    }
}