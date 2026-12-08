package vsas.service;

import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ScrollEditService {

    private final ScrollRepository repository;
    private final Path fileStore;

    public ScrollEditService(ScrollRepository repository) {
        this(repository, Path.of("data", "files"));
    }

    public ScrollEditService(ScrollRepository repository, Path fileStore) {
        this.repository = repository;
        this.fileStore = fileStore.toAbsolutePath().normalize();
    }

    public boolean editScroll(
            String scrollId,
            String userId,
            String newName
    ) {
        Scroll scroll = repository.findById(scrollId).orElse(null);

        if (scroll == null || userId == null ||
                !userId.equals(scroll.getUploaderId())) {
            return false;
        }

        if (newName == null || newName.isBlank()) {
            return false;
        }

        scroll.setName(newName);
        repository.save(scroll);
        return true;
    }

    public boolean replaceScrollFile(
            String scrollId,
            String userId,
            Path newFile
    ) {
        Scroll scroll = repository.findById(scrollId).orElse(null);

        if (scroll == null || userId == null ||
                !userId.equals(scroll.getUploaderId())) {
            return false;
        }

        if (newFile == null ||
                !Files.isRegularFile(newFile, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }

        Path oldFile;
        try {
            oldFile = Path.of(scroll.getFilePath())
                    .toAbsolutePath().normalize();

            if (!oldFile.startsWith(fileStore) ||
                    oldFile.equals(fileStore) ||
                    !Files.isRegularFile(
                            oldFile, LinkOption.NOFOLLOW_LINKS)) {
                return false;
            }

            Files.createDirectories(fileStore);

            if (Files.isSymbolicLink(fileStore)) {
                return false;
            }

            String filename = newFile.getFileName().toString();
            int dot = filename.lastIndexOf('.');

            String extension = dot >= 0
                    ? filename.substring(dot)
                    : ".scroll";

            Path replacement = Files.createTempFile(
                    fileStore,
                    scroll.getScrollId() + "_",
                    extension
            );

            try {
                Files.copy(
                        newFile,
                        replacement,
                        StandardCopyOption.REPLACE_EXISTING
                );

                String oldPath = scroll.getFilePath();
                scroll.setFilePath(replacement.toString());

                try {
                    repository.save(scroll);
                } catch (RuntimeException e) {
                    scroll.setFilePath(oldPath);
                    throw e;
                }

                // The repository now references the new file.
                // Remove the old managed file.
                try {
                    Files.delete(oldFile);
                } catch (IOException e) {
                    System.out.println(
                            "Warning: old scroll file could not be removed."
                    );
                }

                return true;

            } catch (IOException | RuntimeException e) {
                Files.deleteIfExists(replacement);
                throw e;
            }

        } catch (IOException | RuntimeException e) {
            System.out.println(
                    "Unable to replace scroll file: " + e.getMessage()
            );
            return false;
        }
    }
}
