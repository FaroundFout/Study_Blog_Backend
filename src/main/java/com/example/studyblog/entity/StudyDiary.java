package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("study_diary")
@EqualsAndHashCode(callSuper = true)
public class StudyDiary extends BaseEntity {

    private LocalDate diaryDate;
    private String title;
    private String contentMd;
    private String mood;
    private BigDecimal studyHours;
    private String tagsText;
    private String visibility;
}
