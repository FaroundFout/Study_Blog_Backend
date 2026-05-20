package com.example.studyblog.vo.project;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProjectDetailVO {

    private Long id;
    private String name;
    private String slug;
    private String summary;
    private String descriptionMd;
    private String techStack;
    private String githubUrl;
    private String demoUrl;
    private String coverImage;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer sort;
    private Integer isFeatured;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
