package com.example.studyblog.dto.upload;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UploadedFileQueryRequest extends PageQuery {

    private String keyword;
}
