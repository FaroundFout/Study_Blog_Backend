package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.tag.TagQueryRequest;
import com.example.studyblog.dto.tag.TagSaveRequest;
import com.example.studyblog.entity.ArticleTag;
import com.example.studyblog.entity.ArticleTagRel;
import com.example.studyblog.mapper.ArticleTagMapper;
import com.example.studyblog.mapper.ArticleTagRelMapper;
import com.example.studyblog.service.ArticleTagService;
import com.example.studyblog.vo.tag.TagVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ArticleTagServiceImpl extends ServiceImpl<ArticleTagMapper, ArticleTag> implements ArticleTagService {

    private final ArticleTagRelMapper articleTagRelMapper;

    public ArticleTagServiceImpl(ArticleTagRelMapper articleTagRelMapper) {
        this.articleTagRelMapper = articleTagRelMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(TagSaveRequest request) {
        checkSlugUnique(request.getSlug(), null);
        ArticleTag entity = new ArticleTag();
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TagSaveRequest request) {
        ArticleTag entity = getByIdOrThrow(id);
        checkSlugUnique(request.getSlug(), id);
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public TagVO getDetail(Long id) {
        return toVO(getByIdOrThrow(id));
    }

    @Override
    public PageResult<TagVO> getAdminPage(TagQueryRequest request) {
        Page<ArticleTag> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<ArticleTag>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(ArticleTag::getName, request.getKeyword())
                                        .or()
                                        .like(ArticleTag::getSlug, request.getKeyword()))
                        .orderByDesc(ArticleTag::getCreatedAt));
        List<TagVO> list = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public List<TagVO> getPublicList() {
        return list(new LambdaQueryWrapper<ArticleTag>().orderByDesc(ArticleTag::getCreatedAt))
                .stream().map(this::toVO).toList();
    }

    @Override
    public List<TagVO> getByArticleId(Long articleId) {
        List<ArticleTagRel> relList = articleTagRelMapper.selectList(new LambdaQueryWrapper<ArticleTagRel>()
                .eq(ArticleTagRel::getArticleId, articleId));
        if (relList.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> tagIds = relList.stream().map(ArticleTagRel::getTagId).collect(Collectors.toSet());
        return listByIds(tagIds).stream().map(this::toVO).toList();
    }

    @Override
    public Map<Long, TagVO> getTagMap(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return listByIds(ids).stream().map(this::toVO).collect(Collectors.toMap(TagVO::getId, item -> item, (a, b) -> a));
    }

    private void checkSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(ArticleTag::getId, excludeId);
        }
        Long count = baseMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("标签 slug 已存在");
        }
    }

    private ArticleTag getByIdOrThrow(Long id) {
        ArticleTag entity = getById(id);
        if (entity == null) {
            throw new BusinessException("标签不存在");
        }
        return entity;
    }

    private TagVO toVO(ArticleTag entity) {
        TagVO vo = new TagVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setSlug(entity.getSlug());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
