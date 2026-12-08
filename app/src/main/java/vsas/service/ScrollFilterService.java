package vsas.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

public class ScrollFilterService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final ScrollRepository repository;

    public ScrollFilterService(ScrollRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public boolean isValidScrollId(String scrollId) {
        return scrollId != null
                && scrollId.matches("S\\d{6}");
    }

    public boolean isValidUploadDate(String date) {
        if (date == null
                || !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        try {
            LocalDate parsed = LocalDate.parse(date, DATE_FORMAT);

            return parsed.getYear() <= 2026
                    && !parsed.isAfter(LocalDate.now());

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public List<Scroll> filterByUploaderId(String uploaderId) {
        return repository.findAll().stream()
                .filter(scroll -> Objects.equals(
                        scroll.getUploaderId(), uploaderId))
                .toList();
    }

    public List<Scroll> filterByScrollId(String scrollId) {
        if (!isValidScrollId(scrollId)) {
            return List.of();
        }

        return repository.findAll().stream()
                .filter(scroll -> Objects.equals(
                        scroll.getScrollId(), scrollId))
                .toList();
    }

    public List<Scroll> filterByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }

        String search = name.trim().toLowerCase(Locale.ROOT);

        return repository.findAll().stream()
                .filter(scroll -> scroll.getName() != null
                        && scroll.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(search))
                .toList();
    }

    public List<Scroll> filterByUploadDate(String uploadDate) {
        if (!isValidUploadDate(uploadDate)) {
            return List.of();
        }

        return repository.findAll().stream()
                .filter(scroll -> Objects.equals(
                        scroll.getUploadDate(), uploadDate))
                .toList();
    }
}
