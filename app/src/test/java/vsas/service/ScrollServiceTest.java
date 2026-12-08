package vsas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.ScrollRepository;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrollServiceTest {
    @TempDir
    Path tempDir;

    private ScrollRepository repo;
    private ScrollService service;
    private Path source;
    private final User user = new User("testuser", "hash", "Test User", "a@b.com", "0400000000", "K1", UserType.USER);

    @BeforeEach
    void setUp() throws Exception {
        repo = new ScrollRepository(tempDir.resolve("data/scrolls.json"));
        service = new ScrollService(repo, new IdGenerator(), tempDir.resolve("files"));
        source = tempDir.resolve("wisdom.bin");
        Files.write(source, new byte[]{1, 2, 3});
    }

    @Test
    void uploadStoresFileAndRecord() throws Exception {
        Scroll scroll = service.upload("Ancient Wisdom", source, user);
        assertTrue(repo.findById(scroll.getScrollId()).isPresent());
        assertEquals("K1", scroll.getUploaderId());
        assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(Path.of(scroll.getFilePath())));
    }

    @Test
    void rejectsDuplicateName() {
        service.upload("Ancient Wisdom", source, user);
        assertThrows(IllegalArgumentException.class, () -> service.upload("Ancient Wisdom", source, user));
    }

    @Test
    void rejectsGuestAndNullUser() {
        User guest = new User("guest", "", "Guest", "", "", "G", UserType.GUEST);
        assertThrows(IllegalStateException.class, () -> service.upload("Scroll", source, guest));
        assertThrows(IllegalStateException.class, () -> service.upload("Scroll", source, null));
    }

    @Test
    void rejectsBlankNameAndMissingFile() {
        assertThrows(IllegalArgumentException.class, () -> service.upload(" ", source, user));
        assertThrows(IllegalArgumentException.class, () -> service.upload("Scroll", tempDir.resolve("nope.bin"), user));
    }
}