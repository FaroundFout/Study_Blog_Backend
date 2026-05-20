package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.article.ArticlePublicQueryRequest;
import com.example.studyblog.service.ArticleService;
import com.example.studyblog.vo.article.ArticleDetailVO;
import com.example.studyblog.vo.article.ArticleListVO;
import com.example.studyblog.vo.common.ArchiveVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公开文章接口")
@RestController
@RequestMapping("/api/public/articles")
public class PublicArticleController {

    private final ArticleService articleService;

    public PublicArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Operation(summary = "分页获取已发布文章")
    @GetMapping
    public Result<PageResult<ArticleListVO>> page(@Valid ArticlePublicQueryRequest request) {
        return Result.success(articleService.getPublicPage(request));
    }

    @Operation(summary = "按关键字搜索文章")
    @GetMapping("/search")
    public Result<PageResult<ArticleListVO>> search(@Valid ArticlePublicQueryRequest request) {
        return Result.success(articleService.getPublicPage(request));
    }

    @Operation(summary = "获取文章归档")
    @GetMapping("/archive")
    public Result<List<ArchiveVO>> archive() {
        return Result.success(articleService.getArchiveList());
    }

    @Operation(summary = "根据 slug 获取文章详情")
    @GetMapping("/slug/{slug}")
    public Result<ArticleDetailVO> detailBySlug(@PathVariable String slug) {
        return Result.success(articleService.getPublicDetailBySlug(slug));
    }

    @Operation(summary = "根据 ID 获取文章详情")
    @GetMapping("/{id}")
    public Result<ArticleDetailVO> detail(@PathVariable Long id) {
        return Result.success(articleService.getPublicDetailById(id));
    }
}
