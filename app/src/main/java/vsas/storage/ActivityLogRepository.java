package vsas.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import vsas.model.ActivityEvent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** US-22: saves activity log events to a JSON file (same approach as UserRepository/ScrollRepository). */
public class ActivityLogRepository {
    private static final Type LIST_TYPE = new TypeToken<List<ActivityEvent>>() { }.getType();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private final List<ActivityEvent> events;

    public ActivityLogRepository(Path file) {
        this.file = file;
        this.events = load();
    }

    /** Adds an event to the end of the log and writes the file. */
    public void append(ActivityEvent event) {
        events.add(event);
        persist();
    }

    /** All events, oldest first. */
    public List<ActivityEvent> findAll() {
        return List.copyOf(events);
    }

    private List<ActivityEvent> load() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            List<ActivityEvent> loaded = gson.fromJson(Files.readString(file), LIST_TYPE);
            return loaded == null ? new ArrayList<>() : new ArrayList<>(loaded);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    private void persist() {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, gson.toJson(events, LIST_TYPE));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}
