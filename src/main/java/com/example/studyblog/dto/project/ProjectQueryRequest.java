package com.example.studyblog.dto.project;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProjectQueryRequest extends PageQuery {

    private String keyword;
    private String status;
    private Integer isFeatured;
}
