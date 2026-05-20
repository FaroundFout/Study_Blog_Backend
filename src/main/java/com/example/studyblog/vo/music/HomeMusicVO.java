package com.example.studyblog.vo.music;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HomeMusicVO {

    private Long id;
    private String title;
    private String artist;
    private String coverUrl;
    private String ossObjectKey;
    private String fileUrl;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private Integer durationSeconds;
    private Long playCount;
    private Long likeCount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
