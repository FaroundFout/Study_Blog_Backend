package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.article.ArticlePublicQueryRequest;
import com.example.studyblog.dto.article.ArticleQueryRequest;
import com.example.studyblog.dto.article.ArticleSaveRequest;
import com.example.studyblog.vo.article.ArticleDetailVO;
import com.example.studyblog.vo.article.ArticleListVO;
import com.example.studyblog.vo.common.ArchiveVO;

import java.util.List;

public interface ArticleService {

    Long create(ArticleSaveRequest request, Long authorId);

    void update(Long id, ArticleSaveRequest request, Long authorId);

    void delete(Long id);

    ArticleDetailVO getAdminDetail(Long id);

    PageResult<ArticleListVO> getAdminPage(ArticleQueryRequest request);

    PageResult<ArticleListVO> getPublicPage(ArticlePublicQueryRequest request);

    ArticleDetailVO getPublicDetailById(Long id);

    ArticleDetailVO getPublicDetailBySlug(String slug);

    List<ArchiveVO> getArchiveList();

    List<ArticleListVO> getLatestPublished(int limit);
}
