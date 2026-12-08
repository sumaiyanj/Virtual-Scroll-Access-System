package vsas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

class ScrollFilterServiceTest {

    @TempDir
    Path tempDir;

    private ScrollRepository repository;
    private ScrollFilterService service;

    @BeforeEach
    void setUp() {
        repository = new ScrollRepository(
                tempDir.resolve("scrolls.json"));

        repository.save(new Scroll(
                "S000101",
                "Magic Spells",
                "u1",
                "2026-10-14",
                "a.txt"));

        repository.save(new Scroll(
                "S000102",
                "Magic History",
                "u2",
                "2026-10-15",
                "b.txt"));

        repository.save(new Scroll(
                "S000103",
                "Science",
                "u1",
                "2026-10-14",
                "c.txt"));

        service = new ScrollFilterService(repository);
    }

    // Test filtering by uploader ID.
    @Test
    void filtersByUploaderId() {
        List<Scroll> results =
                service.filterByUploaderId("u1");

        assertEquals(2, results.size());

        assertTrue(results.stream()
                .allMatch(scroll ->
                        scroll.getUploaderId().equals("u1")));
    }

    // Test filtering by scroll ID.
    @Test
    void filtersByScrollId() {
        List<Scroll> results =
                service.filterByScrollId("S000102");

        assertEquals(1, results.size());
        assertEquals(
                "Magic History",
                results.get(0).getName());
    }

    // Test partial and case-insensitive name matching.
    @Test
    void filtersByPartialCaseInsensitiveName() {
        List<Scroll> results =
                service.filterByName("mAgIc");

        assertEquals(2, results.size());

        assertTrue(results.stream()
                .allMatch(scroll ->
                        scroll.getName()
                                .toLowerCase()
                                .contains("magic")));
    }

    // Test filtering by upload date.
    @Test
    void filtersByUploadDate() {
        List<Scroll> results =
                service.filterByUploadDate("2026-10-14");

        assertEquals(2, results.size());

        assertTrue(results.stream()
                .allMatch(scroll ->
                        scroll.getUploadDate()
                                .equals("2026-10-14")));
    }

    // Test when no scrolls match the search.
    @Test
    void returnsEmptyWhenNothingMatches() {
        assertTrue(service.filterByUploaderId(
                "missing").isEmpty());

        assertTrue(service.filterByScrollId(
                "S999999").isEmpty());

        assertTrue(service.filterByName(
                "missing").isEmpty());

        assertTrue(service.filterByUploadDate(
                "2020-01-01").isEmpty());

        assertTrue(service.filterByName(
                "  ").isEmpty());
    }

    // Filtering must not change stored scrolls.
    @Test
    void filteringDoesNotChangeRepository() {
        service.filterByName("magic");
        service.filterByUploaderId("u1");
        service.filterByScrollId("S000101");
        service.filterByUploadDate("2026-10-14");

        assertEquals(3, repository.findAll().size());

        assertTrue(repository.findById(
                "S000101").isPresent());

        assertTrue(repository.findById(
                "S000102").isPresent());

        assertTrue(repository.findById(
                "S000103").isPresent());
    }

    // Test valid and invalid scroll ID formats.
    @Test
    void validatesScrollIdFormat() {
        assertTrue(service.isValidScrollId("S123456"));
        assertTrue(service.isValidScrollId("S000001"));

        assertFalse(service.isValidScrollId("123456S"));
        assertFalse(service.isValidScrollId("S12345"));
        assertFalse(service.isValidScrollId("S1234567"));
        assertFalse(service.isValidScrollId("SABC123"));
        assertFalse(service.isValidScrollId("s123456"));
        assertFalse(service.isValidScrollId(""));
        assertFalse(service.isValidScrollId(null));
    }

    // Test valid upload dates.
    @Test
    void acceptsValidUploadDates() {
        assertTrue(service.isValidUploadDate(
                "2026-10-28"));

        assertTrue(service.isValidUploadDate(
                "2026-01-01"));

        assertTrue(service.isValidUploadDate(
                "2024-02-29"));
    }

    // Test invalid month and day values.
    @Test
    void rejectsInvalidCalendarDates() {
        assertFalse(service.isValidUploadDate(
                "2026-13-01"));

        assertFalse(service.isValidUploadDate(
                "2026-00-01"));

        assertFalse(service.isValidUploadDate(
                "2026-10-32"));

        assertFalse(service.isValidUploadDate(
                "2026-02-30"));

        assertFalse(service.isValidUploadDate(
                "2026-04-31"));

        assertFalse(service.isValidUploadDate(
                "2025-02-29"));
    }

    // Test dates after 2026 and incorrect formats.
    @Test
    void rejectsInvalidDateFormatsAndFutureYears() {
        assertFalse(service.isValidUploadDate(
                "2027-01-01"));

        assertFalse(service.isValidUploadDate(
                "28-10-2026"));

        assertFalse(service.isValidUploadDate(
                "2026/10/28"));

        assertFalse(service.isValidUploadDate(
                "2026-1-1"));

        assertFalse(service.isValidUploadDate(""));
        assertFalse(service.isValidUploadDate(null));
    }

    // Invalid scroll IDs must not return results.
    @Test
    void rejectsInvalidScrollIdSearches() {
        assertTrue(service.filterByScrollId(
                "123456S").isEmpty());

        assertTrue(service.filterByScrollId(
                "S12345").isEmpty());

        assertTrue(service.filterByScrollId(
                "SABC123").isEmpty());
    }

    // Invalid dates must not return results.
    @Test
    void rejectsInvalidDateSearches() {
        assertTrue(service.filterByUploadDate(
                "2026-13-01").isEmpty());

        assertTrue(service.filterByUploadDate(
                "2026-02-30").isEmpty());

        assertTrue(service.filterByUploadDate(
                "2027-01-01").isEmpty());
    }
}
