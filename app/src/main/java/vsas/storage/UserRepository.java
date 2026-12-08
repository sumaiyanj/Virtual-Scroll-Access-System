package vsas.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import vsas.model.User;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private static final Type LIST_TYPE = new TypeToken<List<User>>() { }.getType();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private final List<User> users;

    public UserRepository(Path file) {
        this.file = file;
        this.users = load();
    }

    public void save(User user) {
        users.removeIf(u -> u.getUsername().equals(user.getUsername()));
        users.add(user);
        persist();
    }

    public Optional<User> findByUsername(String username) {
        return users.stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    public Optional<User> findByIdKey(String idKey) {
        return users.stream().filter(u -> u.getIdKey().equals(idKey)).findFirst();
    }

    public List<User> findAll() {
        return List.copyOf(users);
    }

    public boolean delete(String username) {
        boolean removed = users.removeIf(u -> u.getUsername().equals(username));
        if (removed) {
            persist();
        }
        return removed;
    }

    private List<User> load() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            List<User> loaded = gson.fromJson(Files.readString(file), LIST_TYPE);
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
            Files.writeString(file, gson.toJson(users, LIST_TYPE));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}