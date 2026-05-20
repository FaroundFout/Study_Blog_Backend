package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.article.ArticlePublicQueryRequest;
import com.example.studyblog.service.ArticleService;
import com.example.studyblog.service.ArticleTagService;
import com.example.studyblog.vo.article.ArticleListVO;
import com.example.studyblog.vo.tag.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公开文章标签")
@RestController
@RequestMapping("/api/public/tags")
public class PublicTagController {

    private final ArticleTagService articleTagService;
    private final ArticleService articleService;

    public PublicTagController(ArticleTagService articleTagService, ArticleService articleService) {
        this.articleTagService = articleTagService;
        this.articleService = articleService;
    }

    @Operation(summary = "获取标签列表")
    @GetMapping
    public Result<List<TagVO>> list() {
        return Result.success(articleTagService.getPublicList());
    }

    @Operation(summary = "获取某标签下的文章")
    @GetMapping("/{id}/articles")
    public Result<PageResult<ArticleListVO>> articles(@PathVariable Long id, @Valid ArticlePublicQueryRequest request) {
        request.setTagId(id);
        return Result.success(articleService.getPublicPage(request));
    }
}
