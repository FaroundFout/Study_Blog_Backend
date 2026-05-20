package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.resource.ResourceCollectionQueryRequest;
import com.example.studyblog.dto.resource.ResourceCollectionSaveRequest;
import com.example.studyblog.entity.ResourceCollection;
import com.example.studyblog.mapper.ResourceCollectionMapper;
import com.example.studyblog.service.ResourceCollectionService;
import com.example.studyblog.service.ResourceItemService;
import com.example.studyblog.vo.resource.ResourceCollectionVO;
import com.example.studyblog.vo.resource.ResourceItemVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ResourceCollectionServiceImpl extends ServiceImpl<ResourceCollectionMapper, ResourceCollection> implements ResourceCollectionService {

    private final ResourceItemService resourceItemService;

    public ResourceCollectionServiceImpl(ResourceItemService resourceItemService) {
        this.resourceItemService = resourceItemService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ResourceCollectionSaveRequest request) {
        checkSlugUnique(request.getSlug(), null);
        ResourceCollection entity = new ResourceCollection();
        applySaveRequest(entity, request);
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ResourceCollectionSaveRequest request) {
        ResourceCollection entity = getByIdOrThrow(id);
        checkSlugUnique(request.getSlug(), id);
        applySaveRequest(entity, request);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public ResourceCollectionVO getDetail(Long id) {
        return toVO(getByIdOrThrow(id), true);
    }

    @Override
    public PageResult<ResourceCollectionVO> getAdminPage(ResourceCollectionQueryRequest request) {
        Page<ResourceCollection> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<ResourceCollection>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(ResourceCollection::getName, request.getKeyword())
                                        .or()
                                        .like(ResourceCollection::getSlug, request.getKeyword()))
                        .orderByAsc(ResourceCollection::getSort)
                        .orderByDesc(ResourceCollection::getCreatedAt));
        List<ResourceCollectionVO> list = page.getRecords().stream().map(item -> toVO(item, false)).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public List<ResourceCollectionVO> getPublicCollections(boolean includeItems) {
        return list(new LambdaQueryWrapper<ResourceCollection>()
                .orderByAsc(ResourceCollection::getSort)
                .orderByDesc(ResourceCollection::getCreatedAt)).stream().map(item -> toVO(item, includeItems)).toList();
    }

    private void checkSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<ResourceCollection> wrapper = new LambdaQueryWrapper<ResourceCollection>()
                .eq(ResourceCollection::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(ResourceCollection::getId, excludeId);
        }
        Long count = baseMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("资源分组 slug 已存在");
        }
    }

    private ResourceCollection getByIdOrThrow(Long id) {
        ResourceCollection entity = getById(id);
        if (entity == null) {
            throw new BusinessException("资源分组不存在");
        }
        return entity;
    }

    private void applySaveRequest(ResourceCollection entity, ResourceCollectionSaveRequest request) {
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        entity.setDescription(request.getDescription());
        entity.setSort(request.getSort());
    }

    private ResourceCollectionVO toVO(ResourceCollection entity, boolean includeItems) {
        ResourceCollectionVO vo = new ResourceCollectionVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setSlug(entity.getSlug());
        vo.setDescription(entity.getDescription());
        vo.setSort(entity.getSort());
        vo.setCreatedAt(entity.getCreatedAt());
        List<ResourceItemVO> items = resourceItemService.getByCollectionId(entity.getId());
        vo.setItemCount((long) items.size());
        if (includeItems) {
            vo.setItems(items);
        }
        return vo;
    }
}
