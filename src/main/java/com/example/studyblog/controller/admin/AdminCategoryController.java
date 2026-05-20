package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.category.CategoryQueryRequest;
import com.example.studyblog.dto.category.CategorySaveRequest;
import com.example.studyblog.service.ArticleCategoryService;
import com.example.studyblog.vo.category.CategoryVO;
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
@Tag(name = "后台文章分类")
@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final ArticleCategoryService articleCategoryService;

    public AdminCategoryController(ArticleCategoryService articleCategoryService) {
        this.articleCategoryService = articleCategoryService;
    }

    @Operation(summary = "新增文章分类")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CategorySaveRequest request) {
        return Result.success(articleCategoryService.create(request));
    }

    @Operation(summary = "修改文章分类")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CategorySaveRequest request) {
        articleCategoryService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除文章分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleCategoryService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取文章分类详情")
    @GetMapping("/{id}")
    public Result<CategoryVO> detail(@PathVariable Long id) {
        return Result.success(articleCategoryService.getDetail(id));
    }

    @Operation(summary = "分页查询文章分类")
    @GetMapping
    public Result<PageResult<CategoryVO>> page(@Valid CategoryQueryRequest request) {
        return Result.success(articleCategoryService.getAdminPage(request));
    }
}
