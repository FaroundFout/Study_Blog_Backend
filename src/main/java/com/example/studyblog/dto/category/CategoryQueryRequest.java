package com.example.studyblog.dto.category;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CategoryQueryRequest extends PageQuery {

    private String keyword;
}
