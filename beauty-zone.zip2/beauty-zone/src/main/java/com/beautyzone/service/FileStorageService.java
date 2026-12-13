package com.beautyzone.service;

import com.beautyzone.exception.BusinessException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final List<String> ALLOWED = List.of("jpg", "jpeg", "png", "webp", "gif");
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public Path getRoot() {
        return root;
    }

    /** Saves an uploaded image and returns the public URL path, or null if nothing was uploaded. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot + 1).toLowerCase() : "";
        String type = file.getContentType();
        if (type == null || !type.startsWith("image/") || !ALLOWED.contains(ext)) {
            throw new BusinessException("Only JPG, PNG, WEBP or GIF images can be uploaded.");
        }
        try {
            Files.createDirectories(root);
            String name = UUID.randomUUID() + "." + ext;
            Files.copy(file.getInputStream(), root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + name;
        } catch (IOException e) {
            throw new BusinessException("The image could not be saved. Please try again.");
        }
    }
}
