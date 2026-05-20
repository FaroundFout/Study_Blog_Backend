package com.example.studyblog.dto.article;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleQueryRequest extends PageQuery {

    private String title;
    private Long categoryId;
    private String status;
}
