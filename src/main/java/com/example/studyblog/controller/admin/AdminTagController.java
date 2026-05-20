package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.tag.TagQueryRequest;
import com.example.studyblog.dto.tag.TagSaveRequest;
import com.example.studyblog.service.ArticleTagService;
import com.example.studyblog.vo.tag.TagVO;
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
@Tag(name = "后台文章标签")
@RestController
@RequestMapping("/api/admin/tags")
public class AdminTagController {

    private final ArticleTagService articleTagService;

    public AdminTagController(ArticleTagService articleTagService) {
        this.articleTagService = articleTagService;
    }

    @Operation(summary = "新增文章标签")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody TagSaveRequest request) {
        return Result.success(articleTagService.create(request));
    }

    @Operation(summary = "修改文章标签")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody TagSaveRequest request) {
        articleTagService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除文章标签")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleTagService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取标签详情")
    @GetMapping("/{id}")
    public Result<TagVO> detail(@PathVariable Long id) {
        return Result.success(articleTagService.getDetail(id));
    }

    @Operation(summary = "分页查询标签")
    @GetMapping
    public Result<PageResult<TagVO>> page(@Valid TagQueryRequest request) {
        return Result.success(articleTagService.getAdminPage(request));
    }
}
