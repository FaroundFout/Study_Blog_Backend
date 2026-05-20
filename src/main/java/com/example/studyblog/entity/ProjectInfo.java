package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@TableName("project_info")
@EqualsAndHashCode(callSuper = true)
public class ProjectInfo extends BaseEntity {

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
}
