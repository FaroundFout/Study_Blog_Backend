package com.example.studyblog.dto.tag;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TagSaveRequest {

    @NotBlank(message = "标签名称不能为空")
    private String name;

    @NotBlank(message = "标签 slug 不能为空")
    private String slug;
}
