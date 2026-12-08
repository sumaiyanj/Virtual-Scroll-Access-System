
package vsas.service;

import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ScrollDeleteService {

    private final ScrollRepository repository;
    private final Path fileStore;

    public ScrollDeleteService(
            ScrollRepository repository,
            Path fileStore
    ) {
        this.repository = repository;
        this.fileStore = fileStore.toAbsolutePath().normalize();
    }

    public boolean deleteScroll(String scrollId, String userId) {

        Scroll scroll = repository.findById(scrollId).orElse(null);

        if (scroll == null || userId == null ||
                !userId.equals(scroll.getUploaderId())) {
            return false;
        }

        try {
            Path filePath = Path.of(scroll.getFilePath())
                    .toAbsolutePath()
                    .normalize();

            // Only delete files stored inside the VSAS file directory
            if (!filePath.startsWith(fileStore) ||
                    filePath.equals(fileStore)) {
                return false;
            }

            if (!Files.isRegularFile(filePath)) {
                return false;
            }

            Files.delete(filePath);

            return repository.delete(scrollId);

        } catch (IOException | RuntimeException e) {
            System.out.println(
                    "Failed to delete scroll: " + e.getMessage()
            );
            return false;
        }
    }
}
