package com.example.studyblog.vo.upload;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UploadedFileVO {

    private Long id;
    private String originalName;
    private String storedName;
    /**
     * 本地模式存本地路径，OSS 模式存 Object Key。
     */
    private String filePath;
    private String fileUrl;
    private Long fileSize;
    private String contentType;
    private LocalDateTime createdAt;
}
