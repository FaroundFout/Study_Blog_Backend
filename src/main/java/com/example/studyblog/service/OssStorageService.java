package com.example.studyblog.service;

import org.springframework.web.multipart.MultipartFile;

public interface OssStorageService {

    OssStoredObject upload(MultipartFile file, String objectKey);

    void delete(String objectKey);

    record OssStoredObject(String objectKey, String fileUrl) {
    }
}
