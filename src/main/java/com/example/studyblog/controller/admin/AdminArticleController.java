package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.common.context.LoginUserContext;
import com.example.studyblog.dto.article.ArticleQueryRequest;
import com.example.studyblog.dto.article.ArticleSaveRequest;
import com.example.studyblog.service.ArticleService;
import com.example.studyblog.vo.article.ArticleDetailVO;
import com.example.studyblog.vo.article.ArticleListVO;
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
@Tag(name = "后台文章管理")
@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Operation(summary = "新增文章")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ArticleSaveRequest request) {
        return Result.success(articleService.create(request, LoginUserContext.getUserId()));
    }

    @Operation(summary = "修改文章")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleSaveRequest request) {
        articleService.update(id, request, LoginUserContext.getUserId());
        return Result.success();
    }

    @Operation(summary = "删除文章")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取文章详情")
    @GetMapping("/{id}")
    public Result<ArticleDetailVO> detail(@PathVariable Long id) {
        return Result.success(articleService.getAdminDetail(id));
    }

    @Operation(summary = "分页查询文章")
    @GetMapping
    public Result<PageResult<ArticleListVO>> page(@Valid ArticleQueryRequest request) {
        return Result.success(articleService.getAdminPage(request));
    }
}
