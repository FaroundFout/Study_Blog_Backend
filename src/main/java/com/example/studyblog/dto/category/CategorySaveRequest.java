package com.example.studyblog.dto.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategorySaveRequest {

    @NotBlank(message = "分类名称不能为空")
    private String name;

    @NotBlank(message = "分类 slug 不能为空")
    private String slug;

    private Integer sort = 0;
    private String description;
}
