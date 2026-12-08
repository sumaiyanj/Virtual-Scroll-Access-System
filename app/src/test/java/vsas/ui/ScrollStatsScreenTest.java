package vsas.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;
import vsas.service.AdminStatsService;
import vsas.storage.ScrollRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** US-16: admin Scroll Statistics screen. */
class ScrollStatsScreenTest {

    @TempDir
    Path tempDir;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream original;
    private ScrollRepository scrolls;

    @BeforeEach
    void setUp() {
        original = System.out;
        System.setOut(new PrintStream(out));
        scrolls = new ScrollRepository(tempDir.resolve("scrolls.json"));
    }

    @AfterEach
    void tearDown() {
        System.setOut(original);
    }

    @Test
    void showsEmptyMessage() {
        new ScrollStatsScreen(new AdminStatsService(scrolls)).show(new Scanner("\n"));
        assertTrue(out.toString().contains("No scrolls have been uploaded yet."));
    }

    @Test
    void showsTableTotalsAndTopScroll() {
        Scroll fire = new Scroll("S000001", "Fire Spells", "u", "2026-10-20", "f.txt");
        fire.incrementDownloadCount();
        scrolls.save(fire);
        scrolls.save(new Scroll("S000002", "Ice", "u", "2026-10-20", "i.txt"));

        new ScrollStatsScreen(new AdminStatsService(scrolls)).show(new Scanner(""));
        String text = out.toString();

        assertTrue(text.contains("Fire Spells"));
        assertTrue(text.contains("Available"));
        assertTrue(text.contains("Total: 2 scrolls, 2 uploads, 1 downloads"));
        assertTrue(text.contains("Most downloaded: Fire Spells (1)"));
    }

    @Test
    void shortenTrimsLongNames() {
        assertEquals("abc", ScrollStatsScreen.shorten("abc", 10));
        assertEquals("abcdefg...", ScrollStatsScreen.shorten("abcdefghijklmnop", 10));
        assertEquals("(unnamed)", ScrollStatsScreen.shorten(null, 10));
    }
}
