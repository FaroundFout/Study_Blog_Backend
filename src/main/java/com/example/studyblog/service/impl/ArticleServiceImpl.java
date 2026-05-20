package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.article.ArticlePublicQueryRequest;
import com.example.studyblog.dto.article.ArticleQueryRequest;
import com.example.studyblog.dto.article.ArticleSaveRequest;
import com.example.studyblog.entity.Article;
import com.example.studyblog.entity.ArticleCategory;
import com.example.studyblog.entity.ArticleTag;
import com.example.studyblog.entity.ArticleTagRel;
import com.example.studyblog.mapper.ArticleCategoryMapper;
import com.example.studyblog.mapper.ArticleMapper;
import com.example.studyblog.mapper.ArticleTagMapper;
import com.example.studyblog.mapper.ArticleTagRelMapper;
import com.example.studyblog.service.ArticleCategoryService;
import com.example.studyblog.service.ArticleService;
import com.example.studyblog.service.ArticleTagService;
import com.example.studyblog.vo.article.ArticleDetailVO;
import com.example.studyblog.vo.article.ArticleListVO;
import com.example.studyblog.vo.common.ArchiveVO;
import com.example.studyblog.vo.tag.TagVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    private final ArticleTagRelMapper articleTagRelMapper;
    private final ArticleTagMapper articleTagMapper;
    private final ArticleCategoryMapper articleCategoryMapper;
    private final ArticleCategoryService articleCategoryService;
    private final ArticleTagService articleTagService;

    public ArticleServiceImpl(ArticleTagRelMapper articleTagRelMapper,
                              ArticleTagMapper articleTagMapper,
                              ArticleCategoryMapper articleCategoryMapper,
                              ArticleCategoryService articleCategoryService,
                              ArticleTagService articleTagService) {
        this.articleTagRelMapper = articleTagRelMapper;
        this.articleTagMapper = articleTagMapper;
        this.articleCategoryMapper = articleCategoryMapper;
        this.articleCategoryService = articleCategoryService;
        this.articleTagService = articleTagService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ArticleSaveRequest request, Long authorId) {
        checkSlugUnique(request.getSlug(), null);
        validateCategoryAndTags(request.getCategoryId(), request.getTagIds());
        Article entity = new Article();
        applySaveRequest(entity, request, authorId);
        save(entity);
        saveTagRelations(entity.getId(), request.getTagIds());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ArticleSaveRequest request, Long authorId) {
        Article entity = getByIdOrThrow(id);
        checkSlugUnique(request.getSlug(), id);
        validateCategoryAndTags(request.getCategoryId(), request.getTagIds());
        applySaveRequest(entity, request, authorId);
        if (!StringUtils.hasText(entity.getStatus())) {
            entity.setStatus(request.getStatus());
        }
        updateById(entity);
        saveTagRelations(id, request.getTagIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
        articleTagRelMapper.hardDeleteByArticleId(id);
    }

    @Override
    public ArticleDetailVO getAdminDetail(Long id) {
        return toDetailVO(getByIdOrThrow(id), false);
    }

    @Override
    public PageResult<ArticleListVO> getAdminPage(ArticleQueryRequest request) {
        Page<Article> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<Article>()
                        .like(StringUtils.hasText(request.getTitle()), Article::getTitle, request.getTitle())
                        .eq(request.getCategoryId() != null, Article::getCategoryId, request.getCategoryId())
                        .eq(StringUtils.hasText(request.getStatus()), Article::getStatus, request.getStatus())
                        .orderByDesc(Article::getUpdatedAt)
                        .orderByDesc(Article::getCreatedAt));
        return buildArticlePageResult(page.getRecords(), page.getTotal(), request.getPageNum(), request.getPageSize());
    }

    @Override
    public PageResult<ArticleListVO> getPublicPage(ArticlePublicQueryRequest request) {
        List<Long> articleIdsByTag = resolveArticleIdsByTagId(request.getTagId());
        if (request.getTagId() != null && articleIdsByTag.isEmpty()) {
            return PageResult.empty(request.getPageNum(), request.getPageSize());
        }

        Page<Article> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, "published")
                        .eq(request.getCategoryId() != null, Article::getCategoryId, request.getCategoryId())
                        .in(request.getTagId() != null, Article::getId, articleIdsByTag)
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(Article::getTitle, request.getKeyword())
                                        .or()
                                        .like(Article::getSummary, request.getKeyword()))
                        .orderByDesc(Article::getIsTop)
                        .orderByAsc(Article::getSort)
                        .orderByDesc(Article::getPublishTime)
                        .orderByDesc(Article::getCreatedAt));
        return buildArticlePageResult(page.getRecords(), page.getTotal(), request.getPageNum(), request.getPageSize());
    }

    @Override
    public ArticleDetailVO getPublicDetailById(Long id) {
        Article entity = getPublishedArticle(new LambdaQueryWrapper<Article>()
                .eq(Article::getId, id)
                .last("limit 1"));
        increaseViewCount(id);
        entity.setViewCount(entity.getViewCount() == null ? 1L : entity.getViewCount() + 1);
        return toDetailVO(entity, true);
    }

    @Override
    public ArticleDetailVO getPublicDetailBySlug(String slug) {
        Article entity = getPublishedArticle(new LambdaQueryWrapper<Article>()
                .eq(Article::getSlug, slug)
                .last("limit 1"));
        increaseViewCount(entity.getId());
        entity.setViewCount(entity.getViewCount() == null ? 1L : entity.getViewCount() + 1);
        return toDetailVO(entity, true);
    }

    @Override
    public List<ArchiveVO> getArchiveList() {
        return baseMapper.selectArchiveList();
    }

    @Override
    public List<ArticleListVO> getLatestPublished(int limit) {
        List<Article> articles = list(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, "published")
                .orderByDesc(Article::getIsTop)
                .orderByAsc(Article::getSort)
                .orderByDesc(Article::getPublishTime)
                .last("limit " + limit));
        return buildArticleVOList(articles);
    }

    private void checkSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(Article::getId, excludeId);
        }
        Long count = baseMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("文章 slug 已存在");
        }
    }

    private void validateCategoryAndTags(Long categoryId, List<Long> tagIds) {
        if (categoryId != null) {
            ArticleCategory category = articleCategoryMapper.selectById(categoryId);
            if (category == null) {
                throw new BusinessException("文章分类不存在");
            }
        }
        if (!CollectionUtils.isEmpty(tagIds)) {
            List<Long> distinctIds = new ArrayList<>(new LinkedHashSet<>(tagIds));
            Long count = articleTagMapper.selectCount(new LambdaQueryWrapper<ArticleTag>().in(ArticleTag::getId, distinctIds));
            if (count == null || count != distinctIds.size()) {
                throw new BusinessException("文章标签不存在或已失效");
            }
        }
    }

    private void applySaveRequest(Article entity, ArticleSaveRequest request, Long authorId) {
        entity.setTitle(request.getTitle());
        entity.setSlug(request.getSlug());
        entity.setSummary(request.getSummary());
        entity.setCoverImage(request.getCoverImage());
        entity.setContentMd(request.getContentMd());
        entity.setContentHtml(request.getContentHtml());
        entity.setAuthorId(authorId);
        entity.setCategoryId(request.getCategoryId());
        entity.setStatus(request.getStatus());
        entity.setIsTop(request.getIsTop() == null ? 0 : request.getIsTop());
        entity.setSort(request.getSort() == null ? 0 : request.getSort());
        entity.setWordCount(calculateWordCount(request.getContentMd()));
        if (entity.getViewCount() == null) {
            entity.setViewCount(0L);
        }
        if ("published".equals(request.getStatus())) {
            if (request.getPublishTime() != null) {
                entity.setPublishTime(request.getPublishTime());
            } else if (entity.getPublishTime() == null) {
                entity.setPublishTime(LocalDateTime.now());
            }
        } else {
            entity.setPublishTime(request.getPublishTime());
        }
    }

    private int calculateWordCount(String contentMd) {
        if (!StringUtils.hasText(contentMd)) {
            return 0;
        }
        return contentMd.replaceAll("\\s+", "").length();
    }

    private void saveTagRelations(Long articleId, List<Long> tagIds) {
        articleTagRelMapper.hardDeleteByArticleId(articleId);
        if (CollectionUtils.isEmpty(tagIds)) {
            return;
        }
        List<Long> distinctIds = new ArrayList<>(new LinkedHashSet<>(tagIds));
        for (Long tagId : distinctIds) {
            ArticleTagRel rel = new ArticleTagRel();
            rel.setArticleId(articleId);
            rel.setTagId(tagId);
            articleTagRelMapper.insert(rel);
        }
    }

    private List<Long> resolveArticleIdsByTagId(Long tagId) {
        if (tagId == null) {
            return Collections.emptyList();
        }
        return articleTagRelMapper.selectList(new LambdaQueryWrapper<ArticleTagRel>()
                .eq(ArticleTagRel::getTagId, tagId)).stream().map(ArticleTagRel::getArticleId).toList();
    }

    private Article getByIdOrThrow(Long id) {
        Article entity = getById(id);
        if (entity == null) {
            throw new BusinessException("文章不存在");
        }
        return entity;
    }

    private Article getPublishedArticle(LambdaQueryWrapper<Article> wrapper) {
        Article entity = getOne(wrapper.eq(Article::getStatus, "published"));
        if (entity == null) {
            throw new BusinessException("文章不存在");
        }
        return entity;
    }

    private void increaseViewCount(Long id) {
        baseMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, id)
                .setSql("view_count = view_count + 1"));
    }

    private PageResult<ArticleListVO> buildArticlePageResult(List<Article> records, long total, long pageNum, long pageSize) {
        return new PageResult<>(total, pageNum, pageSize, buildArticleVOList(records));
    }

    private List<ArticleListVO> buildArticleVOList(List<Article> articles) {
        if (articles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> categoryIds = articles.stream().map(Article::getCategoryId).filter(id -> id != null).distinct().toList();
        Map<Long, String> categoryNameMap = articleCategoryService.getNameMap(categoryIds);
        Map<Long, List<TagVO>> tagMap = buildArticleTagMap(articles.stream().map(Article::getId).toList());
        return articles.stream().map(article -> {
            ArticleListVO vo = new ArticleListVO();
            vo.setId(article.getId());
            vo.setTitle(article.getTitle());
            vo.setSlug(article.getSlug());
            vo.setSummary(article.getSummary());
            vo.setCoverImage(article.getCoverImage());
            vo.setCategoryId(article.getCategoryId());
            vo.setCategoryName(categoryNameMap.get(article.getCategoryId()));
            vo.setStatus(article.getStatus());
            vo.setIsTop(article.getIsTop());
            vo.setViewCount(article.getViewCount());
            vo.setWordCount(article.getWordCount());
            vo.setSort(article.getSort());
            vo.setPublishTime(article.getPublishTime());
            vo.setCreatedAt(article.getCreatedAt());
            vo.setTags(tagMap.getOrDefault(article.getId(), Collections.emptyList()));
            return vo;
        }).toList();
    }

    private ArticleDetailVO toDetailVO(Article entity, boolean publishedOnly) {
        if (publishedOnly && !"published".equals(entity.getStatus())) {
            throw new BusinessException("文章不存在");
        }
        ArticleDetailVO vo = new ArticleDetailVO();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setSlug(entity.getSlug());
        vo.setSummary(entity.getSummary());
        vo.setCoverImage(entity.getCoverImage());
        vo.setContentMd(entity.getContentMd());
        vo.setContentHtml(entity.getContentHtml());
        vo.setAuthorId(entity.getAuthorId());
        vo.setCategoryId(entity.getCategoryId());
        vo.setCategoryName(articleCategoryService.getNameMap(entity.getCategoryId() == null ? Collections.emptyList() : List.of(entity.getCategoryId()))
                .get(entity.getCategoryId()));
        vo.setStatus(entity.getStatus());
        vo.setIsTop(entity.getIsTop());
        vo.setViewCount(entity.getViewCount());
        vo.setWordCount(entity.getWordCount());
        vo.setSort(entity.getSort());
        vo.setPublishTime(entity.getPublishTime());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        vo.setTags(articleTagService.getByArticleId(entity.getId()));
        return vo;
    }

    private Map<Long, List<TagVO>> buildArticleTagMap(List<Long> articleIds) {
        if (CollectionUtils.isEmpty(articleIds)) {
            return Collections.emptyMap();
        }
        List<ArticleTagRel> rels = articleTagRelMapper.selectList(new LambdaQueryWrapper<ArticleTagRel>()
                .in(ArticleTagRel::getArticleId, articleIds));
        if (rels.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> tagIds = rels.stream().map(ArticleTagRel::getTagId).collect(Collectors.toSet());
        Map<Long, TagVO> tagVOMap = articleTagService.getTagMap(new ArrayList<>(tagIds));
        return rels.stream().collect(Collectors.groupingBy(ArticleTagRel::getArticleId,
                Collectors.mapping(rel -> tagVOMap.get(rel.getTagId()),
                        Collectors.filtering(tag -> tag != null, Collectors.toList()))));
    }
}
