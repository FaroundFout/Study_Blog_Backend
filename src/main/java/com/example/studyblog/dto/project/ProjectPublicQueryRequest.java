package com.example.studyblog.dto.project;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProjectPublicQueryRequest extends PageQuery {

    private Integer isFeatured;
}
