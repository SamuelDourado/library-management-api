package com.example.library.service;

import com.example.library.dto.FileUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Profile({"default", "local"})
public class LocalStorageService implements StorageService {

    private final Path rootLocation;

    public LocalStorageService(@Value("${storage.local-path:uploads}") String path) {
        this.rootLocation = Paths.get(path);
    }

    @Override
    public FileUploadResponse upload(MultipartFile file) {
        try {
            if (!Files.exists(rootLocation)) {
                Files.createDirectories(rootLocation);
            }
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path dest = rootLocation.resolve(filename);
            file.transferTo(dest.toFile());
            String url = "/files/" + filename; // in real life: S3 URL
            return new FileUploadResponse(url, file.getOriginalFilename(), file.getSize());
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }
}
