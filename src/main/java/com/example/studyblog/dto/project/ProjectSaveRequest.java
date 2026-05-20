package com.example.studyblog.dto.project;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProjectSaveRequest {

    @NotBlank(message = "项目名称不能为空")
    private String name;

    @NotBlank(message = "项目 slug 不能为空")
    private String slug;

    private String summary;
    private String descriptionMd;
    private String techStack;
    private String githubUrl;
    private String demoUrl;
    private String coverImage;
    private LocalDate startDate;
    private LocalDate endDate;

    @NotBlank(message = "项目状态不能为空")
    private String status;

    private Integer sort = 0;
    private Integer isFeatured = 0;
}
