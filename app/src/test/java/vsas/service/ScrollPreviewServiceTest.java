package vsas.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrollPreviewServiceTest {
    @TempDir
    Path tempDir;

    private final ScrollPreviewService service = new ScrollPreviewService();

    private Scroll scrollFor(Path file) {
        return new Scroll("S123456", "Ancient Wisdom", "K1", "2026-10-28", file.toString());
    }

    @Test
    void previewsTextFile() throws Exception {
        Path file = tempDir.resolve("notes.txt");
        Files.writeString(file, "Hello Whiskers");
        String preview = service.preview(scrollFor(file));
        assertTrue(preview.contains("Name: Ancient Wisdom"));
        assertTrue(preview.contains("ID: S123456"));
        assertTrue(preview.contains("Hello Whiskers"));
    }

    @Test
    void truncatesLongTextFile() throws Exception {
        Path file = tempDir.resolve("long.txt");
        Files.writeString(file, "a".repeat(500));
        assertTrue(service.preview(scrollFor(file)).contains("preview truncated"));
    }

    @Test
    void previewsBinaryFileAsHex() throws Exception {
        Path file = tempDir.resolve("data.bin");
        Files.write(file, new byte[]{0x00, 0x1F, (byte) 0xAB});
        String preview = service.preview(scrollFor(file));
        assertTrue(preview.contains("Binary content"));
        assertTrue(preview.contains("00 1F AB"));
    }

    @Test
    void reportsMissingFile() {
        String preview = service.preview(scrollFor(tempDir.resolve("missing.bin")));
        assertTrue(preview.contains("Scroll file not found."));
    }
}