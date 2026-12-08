package vsas.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import vsas.model.Scroll;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ScrollRepository {
    private static final Type LIST_TYPE = new TypeToken<List<Scroll>>() { }.getType();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private final List<Scroll> scrolls;

    public ScrollRepository(Path file) {
        this.file = file;
        this.scrolls = load();
    }

    public void save(Scroll scroll) {
        scrolls.removeIf(s -> s.getScrollId().equals(scroll.getScrollId()));
        scrolls.add(scroll);
        persist();
    }

    public Optional<Scroll> findById(String scrollId) {
        return scrolls.stream().filter(s -> s.getScrollId().equals(scrollId)).findFirst();
    }

    public Optional<Scroll> findByName(String name) {
        return scrolls.stream().filter(s -> s.getName().equals(name)).findFirst();
    }

    public List<Scroll> findAll() {
        return List.copyOf(scrolls);
    }

    public boolean delete(String scrollId) {
        boolean removed = scrolls.removeIf(s -> s.getScrollId().equals(scrollId));
        if (removed) {
            persist();
        }
        return removed;
    }

    private List<Scroll> load() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            List<Scroll> loaded = gson.fromJson(Files.readString(file), LIST_TYPE);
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
            Files.writeString(file, gson.toJson(scrolls, LIST_TYPE));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}