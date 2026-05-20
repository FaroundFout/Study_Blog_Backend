package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.category.CategoryQueryRequest;
import com.example.studyblog.dto.category.CategorySaveRequest;
import com.example.studyblog.entity.ArticleCategory;
import com.example.studyblog.mapper.ArticleCategoryMapper;
import com.example.studyblog.service.ArticleCategoryService;
import com.example.studyblog.vo.category.CategoryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ArticleCategoryServiceImpl extends ServiceImpl<ArticleCategoryMapper, ArticleCategory> implements ArticleCategoryService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CategorySaveRequest request) {
        checkSlugUnique(request.getSlug(), null);
        ArticleCategory entity = new ArticleCategory();
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        entity.setSort(request.getSort());
        entity.setDescription(request.getDescription());
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CategorySaveRequest request) {
        ArticleCategory entity = getByIdOrThrow(id);
        checkSlugUnique(request.getSlug(), id);
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        entity.setSort(request.getSort());
        entity.setDescription(request.getDescription());
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public CategoryVO getDetail(Long id) {
        return toVO(getByIdOrThrow(id));
    }

    @Override
    public PageResult<CategoryVO> getAdminPage(CategoryQueryRequest request) {
        Page<ArticleCategory> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<ArticleCategory>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(ArticleCategory::getName, request.getKeyword())
                                        .or()
                                        .like(ArticleCategory::getSlug, request.getKeyword()))
                        .orderByAsc(ArticleCategory::getSort)
                        .orderByDesc(ArticleCategory::getCreatedAt));
        List<CategoryVO> list = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public List<CategoryVO> getPublicList() {
        return list(new LambdaQueryWrapper<ArticleCategory>()
                .orderByAsc(ArticleCategory::getSort)
                .orderByDesc(ArticleCategory::getCreatedAt)).stream().map(this::toVO).toList();
    }

    @Override
    public Map<Long, String> getNameMap(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return listByIds(ids).stream().collect(Collectors.toMap(ArticleCategory::getId, ArticleCategory::getName, (a, b) -> a));
    }

    private void checkSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<ArticleCategory> wrapper = new LambdaQueryWrapper<ArticleCategory>()
                .eq(ArticleCategory::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(ArticleCategory::getId, excludeId);
        }
        Long count = baseMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("分类 slug 已存在");
        }
    }

    private ArticleCategory getByIdOrThrow(Long id) {
        ArticleCategory entity = getById(id);
        if (entity == null) {
            throw new BusinessException("分类不存在");
        }
        return entity;
    }

    private CategoryVO toVO(ArticleCategory entity) {
        CategoryVO vo = new CategoryVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setSlug(entity.getSlug());
        vo.setSort(entity.getSort());
        vo.setDescription(entity.getDescription());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
