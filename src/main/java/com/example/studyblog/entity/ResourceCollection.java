package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("resource_collection")
@EqualsAndHashCode(callSuper = true)
public class ResourceCollection extends BaseEntity {

    private String name;
    private String slug;
    private String description;
    private Integer sort;
}
