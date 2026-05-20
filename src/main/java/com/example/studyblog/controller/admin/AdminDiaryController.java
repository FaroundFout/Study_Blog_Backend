package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.diary.DiaryQueryRequest;
import com.example.studyblog.dto.diary.DiarySaveRequest;
import com.example.studyblog.service.StudyDiaryService;
import com.example.studyblog.vo.diary.DiaryDetailVO;
import com.example.studyblog.vo.diary.DiaryListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "后台学习日记")
@RestController
@RequestMapping("/api/admin/diaries")
public class AdminDiaryController {

    private final StudyDiaryService studyDiaryService;

    public AdminDiaryController(StudyDiaryService studyDiaryService) {
        this.studyDiaryService = studyDiaryService;
    }

    @Operation(summary = "新增学习日记")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody DiarySaveRequest request) {
        return Result.success(studyDiaryService.create(request));
    }

    @Operation(summary = "修改学习日记")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DiarySaveRequest request) {
        studyDiaryService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除学习日记")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studyDiaryService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取学习日记详情")
    @GetMapping("/{id}")
    public Result<DiaryDetailVO> detail(@PathVariable Long id) {
        return Result.success(studyDiaryService.getAdminDetail(id));
    }

    @Operation(summary = "分页查询学习日记")
    @GetMapping
    public Result<PageResult<DiaryListVO>> page(@Valid DiaryQueryRequest request) {
        return Result.success(studyDiaryService.getAdminPage(request));
    }
}
