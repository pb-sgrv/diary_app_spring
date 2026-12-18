package ru.study.diary_app_spring.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.study.diary_app_spring.domain.MonthPhoto;
import ru.study.diary_app_spring.repository.MonthPhotoRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.Locale;

@RestController
public class PhotoController {
    private final MonthPhotoRepository photos;
    private final Path directory;

    public PhotoController(MonthPhotoRepository photos, @Value("${app.upload.dir}") String directory) {
        this.photos = photos;
        this.directory = Path.of(directory);
    }

    @GetMapping("/uploads/{id}")
    public ResponseEntity<FileSystemResource> photo(@PathVariable Long id, Principal principal) throws IOException {
        String relative = photos.findByIdAndMonthEntry_User_Login(id, principal.getName())
                .map(MonthPhoto::getFilePath).orElse(null);
        if (relative == null || !Files.isDirectory(directory)) {
            return ResponseEntity.notFound().build();
        }
        Path root = directory.toRealPath();
        Path file = root.resolve(relative).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file) || !file.toRealPath().startsWith(root)) {
            return ResponseEntity.notFound().build();
        }
        String name = file.getFileName().toString();
        String type = switch (name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)) {
            case "jpeg", "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "gif" -> "image/gif";
            case "avif" -> "image/avif";
            case "heic" -> "image/heic";
            default -> null;
        };
        if (type == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(type)).body(new FileSystemResource(file));
    }
}
