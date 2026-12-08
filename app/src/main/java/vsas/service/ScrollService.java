package vsas.service;

import vsas.model.Scroll;
import vsas.model.User;
import vsas.model.UserType;
import vsas.storage.ScrollRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class ScrollService {
    private final ScrollRepository repo;
    private final IdGenerator ids;
    private final Path fileStore;

    public ScrollService(ScrollRepository repo, IdGenerator ids, Path fileStore) {
        this.repo = repo;
        this.ids = ids;
        this.fileStore = fileStore;
    }

    public Scroll upload(String name, Path sourceFile, User uploader) {
        if (uploader == null || uploader.getType() == UserType.GUEST) {
            throw new IllegalStateException("Guests cannot upload scrolls. Please log in.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Scroll name is required.");
        }
        if (repo.findByName(name).isPresent()) {
            throw new IllegalArgumentException("A scroll with this name already exists.");
        }
        if (sourceFile == null || !Files.isRegularFile(sourceFile)) {
            throw new IllegalArgumentException("File not found: " + sourceFile);
        }

        String id = ids.generate("S", 6, candidate -> repo.findById(candidate).isPresent());
        try {
            Files.createDirectories(fileStore);
            Path target = fileStore.resolve(id + "_" + sourceFile.getFileName());
            Files.copy(sourceFile, target, StandardCopyOption.REPLACE_EXISTING);
            Scroll scroll = new Scroll(id, name, uploader.getIdKey(),
                    LocalDate.now().toString(), target.toString());
            repo.save(scroll);
            return scroll;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store the scroll file.", e);
        }
    }
}