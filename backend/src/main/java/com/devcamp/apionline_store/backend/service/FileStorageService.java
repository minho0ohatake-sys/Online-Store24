package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.config.StaticResourceConfig;
import com.devcamp.apionline_store.backend.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private final Path imageDir;

    public FileStorageService(StaticResourceConfig staticResourceConfig) {
        this.imageDir = staticResourceConfig.getUploadDir().resolve("images");
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("File ảnh không được để trống");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw ApiException.badRequest("Ảnh tối đa 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw ApiException.badRequest("Chỉ chấp nhận file ảnh");
        }

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw ApiException.badRequest("Định dạng ảnh không hợp lệ (jpg, jpeg, png, webp, gif)");
        }

        String filename = UUID.randomUUID() + "." + extension;
        try (InputStream input = file.getInputStream()) {
            Files.createDirectories(imageDir);
            Files.copy(input, imageDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                    "Không lưu được ảnh");
        }
        return "/uploads/images/" + filename;
    }
}
