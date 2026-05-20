package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.article.ArticlePublicQueryRequest;
import com.example.studyblog.service.ArticleCategoryService;
import com.example.studyblog.service.ArticleService;
import com.example.studyblog.vo.article.ArticleListVO;
import com.example.studyblog.vo.category.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公开文章分类")
@RestController
@RequestMapping("/api/public/categories")
public class PublicCategoryController {

    private final ArticleCategoryService articleCategoryService;
    private final ArticleService articleService;

    public PublicCategoryController(ArticleCategoryService articleCategoryService, ArticleService articleService) {
        this.articleCategoryService = articleCategoryService;
        this.articleService = articleService;
    }

    @Operation(summary = "获取分类列表")
    @GetMapping
    public Result<List<CategoryVO>> list() {
        return Result.success(articleCategoryService.getPublicList());
    }

    @Operation(summary = "获取某分类下的文章")
    @GetMapping("/{id}/articles")
    public Result<PageResult<ArticleListVO>> articles(@PathVariable Long id, @Valid ArticlePublicQueryRequest request) {
        request.setCategoryId(id);
        return Result.success(articleService.getPublicPage(request));
    }
}
