package vsas.service;

import vsas.model.ActivityEvent;
import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.storage.ActivityLogRepository;

import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * US-22: records logins, uploads, downloads, edits and deletes so admins can audit the system.
 * Logging must never break the feature being logged, so write failures are reported but not thrown.
 */
public class ActivityLogService {
    static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ActivityLogRepository repository;
    private final Clock clock;

    public ActivityLogService(ActivityLogRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    /** The clock can be fixed in tests so timestamps are predictable. */
    public ActivityLogService(ActivityLogRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Records an event that is not about a scroll (login, failed login, logout). */
    public ActivityEvent record(ActivityType type, String username, String details) {
        return save(new ActivityEvent(now(), type, username, null, null, details));
    }

    /** Records an event about a scroll (upload, download, edit, delete). */
    public ActivityEvent record(ActivityType type, String username, Scroll scroll, String details) {
        String id = scroll == null ? null : scroll.getScrollId();
        String name = scroll == null ? null : scroll.getName();
        return save(new ActivityEvent(now(), type, username, id, name, details));
    }

    /** All events, newest first. */
    public List<ActivityEvent> getAll() {
        List<ActivityEvent> all = new ArrayList<>(repository.findAll());
        Collections.reverse(all);
        return all;
    }

    /** The most recent events, newest first. */
    public List<ActivityEvent> getRecent(int limit) {
        List<ActivityEvent> all = getAll();
        return all.subList(0, Math.min(Math.max(limit, 0), all.size()));
    }

    /** Events by one user (case-insensitive), newest first. */
    public List<ActivityEvent> filterByUser(String username) {
        List<ActivityEvent> result = new ArrayList<>();
        for (ActivityEvent e : getAll()) {
            if (e.getUsername() != null && e.getUsername().equalsIgnoreCase(username.trim())) {
                result.add(e);
            }
        }
        return result;
    }

    /** Events of one type, newest first. */
    public List<ActivityEvent> filterByType(ActivityType type) {
        List<ActivityEvent> result = new ArrayList<>();
        for (ActivityEvent e : getAll()) {
            if (e.getType() == type) {
                result.add(e);
            }
        }
        return result;
    }

    /** Events about one scroll, oldest first. Used by AdminStatsService for deleted scrolls. */
    public List<ActivityEvent> forScroll(String scrollId) {
        List<ActivityEvent> result = new ArrayList<>();
        for (ActivityEvent e : repository.findAll()) {
            if (scrollId.equals(e.getScrollId())) {
                result.add(e);
            }
        }
        return result;
    }

    private ActivityEvent save(ActivityEvent event) {
        try {
            repository.append(event);
        } catch (UncheckedIOException e) {
            System.out.println("Warning: could not write to the activity log.");
        }
        return event;
    }

    private String now() {
        return LocalDateTime.now(clock).format(FORMAT);
    }
}
