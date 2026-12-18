package ru.adboard.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/uploads/images")
public class ImageUploadController {

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;

    private final Path uploadDirectory =
            Path.of("uploads").toAbsolutePath().normalize();

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponse upload(@RequestParam("file") MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Выберите JPG-изображение");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Размер изображения не должен превышать 10 МБ"
            );
        }

        byte[] bytes = file.getBytes();

        // JPEG-файл начинается с сигнатуры FF D8 FF.
        if (bytes.length < 3
                || (bytes[0] & 0xFF) != 0xFF
                || (bytes[1] & 0xFF) != 0xD8
                || (bytes[2] & 0xFF) != 0xFF) {
            throw new IllegalArgumentException(
                    "Разрешены только настоящие JPG/JPEG-файлы"
            );
        }

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        if (image == null) {
            throw new IllegalArgumentException(
                    "Не удалось прочитать JPG-изображение"
            );
        }

        Files.createDirectories(uploadDirectory);

        String filename = UUID.randomUUID() + ".jpg";
        Path destination = uploadDirectory.resolve(filename).normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Некорректное имя файла");
        }

        Files.write(destination, bytes);

        return new UploadResponse("/api/uploads/images/" + filename);
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        if (!filename.matches("[a-f0-9-]+\\.jpg")) {
            return ResponseEntity.notFound().build();
        }

        Path imagePath = uploadDirectory.resolve(filename).normalize();

        if (!imagePath.startsWith(uploadDirectory)
                || !Files.isRegularFile(imagePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(imagePath);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic())
                .body(resource);
    }

    public record UploadResponse(String imageUrl) {
    }
}
