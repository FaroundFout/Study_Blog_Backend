package com.example.studyblog.dto.diary;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class DiaryQueryRequest extends PageQuery {

    private String title;
    private String visibility;
    private LocalDate startDate;
    private LocalDate endDate;
}
