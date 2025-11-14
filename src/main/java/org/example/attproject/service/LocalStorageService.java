package org.example.attproject.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class LocalStorageService {

    private final Path root = Paths.get("data/uploads");

    public LocalStorageService() throws IOException {
        // Əgər kök qovluq (data/uploads) yoxdursa, yaradılır
        createDirectoryIfNotExists(root);
    }

    public StoredObject store(MultipartFile file) throws IOException {
        // Əgər root qovluq silinibsə və ya yoxdur, yenidən yaradılır
        createDirectoryIfNotExists(root);

        // Faylı unikal adla saxlamaq
        String stored = UUID.randomUUID().toString();
        Path destination = root.resolve(stored);
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        return new StoredObject(stored, destination.toString());
    }

    public Path resolve(String storedName) {
        return root.resolve(storedName);
    }

    private void createDirectoryIfNotExists(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
    }

    public record StoredObject(String storedName, String storagePath) {}
}
