package com.example.studyblog.vo.resource;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResourceItemVO {

    private Long id;
    private Long collectionId;
    private String title;
    private String summary;
    private String linkUrl;
    private String coverImage;
    private String sourceName;
    private String tagsText;
    private Integer sort;
    private LocalDateTime createdAt;
}
