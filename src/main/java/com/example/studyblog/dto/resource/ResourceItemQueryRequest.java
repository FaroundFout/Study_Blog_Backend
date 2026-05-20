package com.example.studyblog.dto.resource;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ResourceItemQueryRequest extends PageQuery {

    private Long collectionId;
    private String keyword;
}
