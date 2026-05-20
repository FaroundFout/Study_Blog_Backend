package com.example.studyblog.dto.article;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ArticlePublicQueryRequest extends PageQuery {

    private Long categoryId;
    private Long tagId;
    private String keyword;
}
