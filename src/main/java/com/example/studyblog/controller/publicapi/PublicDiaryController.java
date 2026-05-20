package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.diary.DiaryPublicQueryRequest;
import com.example.studyblog.service.StudyDiaryService;
import com.example.studyblog.vo.common.ArchiveVO;
import com.example.studyblog.vo.diary.DiaryDetailVO;
import com.example.studyblog.vo.diary.DiaryListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公开学习日记")
@RestController
@RequestMapping("/api/public/diaries")
public class PublicDiaryController {

    private final StudyDiaryService studyDiaryService;

    public PublicDiaryController(StudyDiaryService studyDiaryService) {
        this.studyDiaryService = studyDiaryService;
    }

    @Operation(summary = "分页获取公开学习日记")
    @GetMapping
    public Result<PageResult<DiaryListVO>> page(@Valid DiaryPublicQueryRequest request) {
        return Result.success(studyDiaryService.getPublicPage(request));
    }

    @Operation(summary = "获取学习日记归档")
    @GetMapping("/archive")
    public Result<List<ArchiveVO>> archive() {
        return Result.success(studyDiaryService.getArchiveList());
    }

    @Operation(summary = "获取公开学习日记详情")
    @GetMapping("/{id}")
    public Result<DiaryDetailVO> detail(@PathVariable Long id) {
        return Result.success(studyDiaryService.getPublicDetail(id));
    }
}
