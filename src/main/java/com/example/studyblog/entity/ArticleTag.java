package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("article_tag")
@EqualsAndHashCode(callSuper = true)
public class ArticleTag extends BaseEntity {

    private String name;
    private String slug;
}
