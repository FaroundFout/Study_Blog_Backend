package com.example.studyblog.dto.tag;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TagQueryRequest extends PageQuery {

    private String keyword;
}
