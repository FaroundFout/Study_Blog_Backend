package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("article_tag_rel")
@EqualsAndHashCode(callSuper = true)
public class ArticleTagRel extends BaseEntity {

    private Long articleId;
    private Long tagId;
}
