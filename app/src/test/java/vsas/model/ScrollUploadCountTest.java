package vsas.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.storage.ScrollRepository;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** US-16: upload counter on Scroll. */
class ScrollUploadCountTest {

    @TempDir
    Path tempDir;

    @Test
    void newScrollStartsWithOneUpload() {
        Scroll s = new Scroll("S000001", "Ice", "u", "2026-10-20", "f.txt");
        assertEquals(1, s.getUploadCount());
        s.incrementUploadCount();
        assertEquals(2, s.getUploadCount());
    }

    @Test
    void uploadCountIsSavedAndLoaded() {
        Path file = tempDir.resolve("scrolls.json");
        Scroll s = new Scroll("S000001", "Ice", "u", "2026-10-20", "f.txt");
        s.incrementUploadCount();
        new ScrollRepository(file).save(s);

        assertEquals(2, new ScrollRepository(file).findById("S000001").orElseThrow().getUploadCount());
    }

    @Test
    void scrollsSavedBeforeThisFeatureLoadWithOneUpload() throws Exception {
        Path file = tempDir.resolve("old.json");
        Files.writeString(file, "[{\"scrollId\":\"S000001\",\"name\":\"Ice\",\"uploaderId\":\"u\","
                + "\"uploadDate\":\"2026-10-20\",\"filePath\":\"f.txt\",\"downloadCount\":3}]");

        Scroll loaded = new ScrollRepository(file).findById("S000001").orElseThrow();
        assertEquals(1, loaded.getUploadCount());
        assertEquals(3, loaded.getDownloadCount());
    }
}
