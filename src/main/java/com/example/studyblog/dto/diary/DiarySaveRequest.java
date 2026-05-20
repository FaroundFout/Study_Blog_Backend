package com.example.studyblog.dto.diary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DiarySaveRequest {

    @NotNull(message = "日记日期不能为空")
    private LocalDate diaryDate;

    @NotBlank(message = "日记标题不能为空")
    private String title;

    @NotBlank(message = "日记内容不能为空")
    private String contentMd;

    private String mood;
    private BigDecimal studyHours;
    private String tagsText;

    @NotBlank(message = "可见性不能为空")
    private String visibility;
}
