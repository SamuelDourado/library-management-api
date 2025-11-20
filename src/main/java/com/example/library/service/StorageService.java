package com.example.library.service;

import com.example.library.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    FileUploadResponse upload(MultipartFile file);
}
