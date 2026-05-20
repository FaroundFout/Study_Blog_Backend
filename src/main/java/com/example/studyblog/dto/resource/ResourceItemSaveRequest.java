package com.example.studyblog.dto.resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResourceItemSaveRequest {

    @NotNull(message = "资源分组不能为空")
    private Long collectionId;

    @NotBlank(message = "资源标题不能为空")
    private String title;

    private String summary;

    @NotBlank(message = "资源链接不能为空")
    private String linkUrl;

    private String coverImage;
    private String sourceName;
    private String tagsText;
    private Integer sort = 0;
}
