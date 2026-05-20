package com.example.studyblog.dto.article;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleSaveRequest {

    @NotBlank(message = "文章标题不能为空")
    private String title;

    @NotBlank(message = "文章 slug 不能为空")
    private String slug;

    private String summary;
    private String coverImage;

    @NotBlank(message = "文章内容不能为空")
    private String contentMd;

    private String contentHtml;
    private Long categoryId;

    @NotBlank(message = "文章状态不能为空")
    private String status;

    private Integer isTop = 0;
    private Integer sort = 0;
    private LocalDateTime publishTime;
    private List<Long> tagIds;
}
