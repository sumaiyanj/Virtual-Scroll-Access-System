package vsas.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ScrollListTest {

    @TempDir
    Path tempDir;

    private ScrollList createScrollList() {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("scrolls.json"));

        repository.save(new Scroll(
                "S001", "Introduction to Java",
                "user1", "2026-10-14", "java.txt"
        ));

        repository.save(new Scroll(
                "S002", "Agile Software Development",
                "user2", "2026-10-14", "agile.txt"
        ));

        repository.save(new Scroll(
                "S003", "Scrum Guide",
                "user3", "2026-10-14", "scrum.txt"
        ));

        return new ScrollList(repository);
    }

    private String runScrollList(ScrollList scrollList, String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));
            scrollList.showScrolls(new Scanner(input));
            return output.toString();
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testScrollListDisplayed() {
        String output = runScrollList(createScrollList(), "5\n");

        assertTrue(output.contains("Introduction to Java"));
        assertTrue(output.contains("Agile Software Development"));
        assertTrue(output.contains("Scrum Guide"));
        assertTrue(output.contains("4. Filter Scrolls"));
        assertTrue(output.contains("5. Back to Main Menu"));
    }

    @Test
    public void testScrollDetails() {
        String output = runScrollList(
                createScrollList(), "1\n5\n5\n");

        assertTrue(output.contains("ID: S001"));
        assertTrue(output.contains("Title: Introduction to Java"));
        assertTrue(output.contains("Uploader: user1"));
        assertTrue(output.contains("Upload Date: 2026-10-14"));
    }

    @Test
    public void testGuestCannotDownload() {
        String output = runScrollList(
                createScrollList(), "1\n2\n5\n5\n");

        assertTrue(output.contains(
                "Guests cannot download scrolls. Please log in."
        ));
    }

    @Test
    public void testInvalidOption() {
        String output = runScrollList(
                createScrollList(), "9\n5\n");

        assertTrue(output.contains("Invalid option."));
    }

    @Test
    public void testEmptyScrollList() {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("empty.json"));

        String output = runScrollList(
                new ScrollList(repository), "2\n");

        assertTrue(output.contains("No scrolls available."));
        assertTrue(output.contains("1. Filter Scrolls"));
        assertTrue(output.contains("2. Back to Main Menu"));
    }

    @Test
    public void testPreviewTextFile() throws IOException {
        Path file = tempDir.resolve("preview.txt");
        Files.writeString(file, "This is a test scroll.");

        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("preview-scrolls.json"));

        repository.save(new Scroll(
                "S004", "Test Scroll", "user1",
                "2026-10-14", file.toString()
        ));

        String output = runScrollList(
                new ScrollList(repository), "1\n1\n5\n3\n");

        assertTrue(output.contains("This is a test scroll."));
    }

    @Test
    public void testPreviewMissingFile() {
        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("missing-scrolls.json"));

        repository.save(new Scroll(
                "S005", "Missing Scroll", "user1",
                "2026-10-14",
                tempDir.resolve("missing.txt").toString()
        ));

        String output = runScrollList(
                new ScrollList(repository), "1\n1\n5\n3\n");

        assertTrue(output.contains("Scroll file not found."));
    }

    @Test
    public void testPreviewBinaryFile() throws IOException {
        Path file = tempDir.resolve("image.png");
        Files.write(file, new byte[]{1, 2, 3});

        ScrollRepository repository =
                new ScrollRepository(tempDir.resolve("image-scrolls.json"));

        repository.save(new Scroll(
                "S006", "Image Scroll", "user1",
                "2026-10-14", file.toString()
        ));

        String output = runScrollList(
                new ScrollList(repository), "1\n1\n5\n3\n");

        assertTrue(output.contains("Binary content"));
        assertTrue(output.contains("01 02 03"));
    }

    @Test
    public void testFilterMenuDisplayed() {
        String output = runScrollList(
                createScrollList(), "4\n5\n5\n");

        assertTrue(output.contains("===== Filter Scrolls ====="));
        assertTrue(output.contains("1. Filter by Uploader ID"));
        assertTrue(output.contains("2. Filter by Scroll ID"));
        assertTrue(output.contains("3. Filter by Scroll Name"));
        assertTrue(output.contains("4. Filter by Upload Date"));
        assertTrue(output.contains("5. Back"));
    }

    @Test
    public void testFilterByScrollName() {
        String output = runScrollList(
                createScrollList(), "4\n3\nJava\n0\n5\n5\n");

        assertTrue(output.contains("===== Filter Results ====="));
        assertTrue(output.contains("Introduction to Java"));
    }
}