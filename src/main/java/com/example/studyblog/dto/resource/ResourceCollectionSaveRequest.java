package com.example.studyblog.dto.resource;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResourceCollectionSaveRequest {

    @NotBlank(message = "分组名称不能为空")
    private String name;

    @NotBlank(message = "分组 slug 不能为空")
    private String slug;

    private String description;
    private Integer sort = 0;
}
