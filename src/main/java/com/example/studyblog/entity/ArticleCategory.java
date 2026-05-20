package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("article_category")
@EqualsAndHashCode(callSuper = true)
public class ArticleCategory extends BaseEntity {

    private String name;
    private String slug;
    private Integer sort;
    private String description;
}
