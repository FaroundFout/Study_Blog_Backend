package com.example.studyblog.vo.diary;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DiaryDetailVO {

    private Long id;
    private LocalDate diaryDate;
    private String title;
    private String contentMd;
    private String mood;
    private BigDecimal studyHours;
    private String tagsText;
    private String visibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
