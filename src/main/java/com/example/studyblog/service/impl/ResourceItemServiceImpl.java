package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.resource.ResourceItemQueryRequest;
import com.example.studyblog.dto.resource.ResourceItemSaveRequest;
import com.example.studyblog.entity.ResourceCollection;
import com.example.studyblog.entity.ResourceItem;
import com.example.studyblog.mapper.ResourceCollectionMapper;
import com.example.studyblog.mapper.ResourceItemMapper;
import com.example.studyblog.service.ResourceItemService;
import com.example.studyblog.vo.resource.ResourceItemVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ResourceItemServiceImpl extends ServiceImpl<ResourceItemMapper, ResourceItem> implements ResourceItemService {

    private final ResourceCollectionMapper resourceCollectionMapper;

    public ResourceItemServiceImpl(ResourceCollectionMapper resourceCollectionMapper) {
        this.resourceCollectionMapper = resourceCollectionMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ResourceItemSaveRequest request) {
        ensureCollectionExists(request.getCollectionId());
        ResourceItem entity = new ResourceItem();
        applySaveRequest(entity, request);
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ResourceItemSaveRequest request) {
        ResourceItem entity = getByIdOrThrow(id);
        ensureCollectionExists(request.getCollectionId());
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
    public ResourceItemVO getDetail(Long id) {
        return toVO(getByIdOrThrow(id));
    }

    @Override
    public PageResult<ResourceItemVO> getAdminPage(ResourceItemQueryRequest request) {
        Page<ResourceItem> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<ResourceItem>()
                        .eq(request.getCollectionId() != null, ResourceItem::getCollectionId, request.getCollectionId())
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(ResourceItem::getTitle, request.getKeyword())
                                        .or()
                                        .like(ResourceItem::getSummary, request.getKeyword()))
                        .orderByAsc(ResourceItem::getSort)
                        .orderByDesc(ResourceItem::getCreatedAt));
        List<ResourceItemVO> list = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public List<ResourceItemVO> getByCollectionId(Long collectionId) {
        return list(new LambdaQueryWrapper<ResourceItem>()
                .eq(ResourceItem::getCollectionId, collectionId)
                .orderByAsc(ResourceItem::getSort)
                .orderByDesc(ResourceItem::getCreatedAt)).stream().map(this::toVO).toList();
    }

    private void ensureCollectionExists(Long collectionId) {
        ResourceCollection collection = resourceCollectionMapper.selectById(collectionId);
        if (collection == null) {
            throw new BusinessException("资源分组不存在");
        }
    }

    private ResourceItem getByIdOrThrow(Long id) {
        ResourceItem entity = getById(id);
        if (entity == null) {
            throw new BusinessException("资源项不存在");
        }
        return entity;
    }

    private void applySaveRequest(ResourceItem entity, ResourceItemSaveRequest request) {
        entity.setCollectionId(request.getCollectionId());
        entity.setTitle(request.getTitle());
        entity.setSummary(request.getSummary());
        entity.setLinkUrl(request.getLinkUrl());
        entity.setCoverImage(request.getCoverImage());
        entity.setSourceName(request.getSourceName());
        entity.setTagsText(request.getTagsText());
        entity.setSort(request.getSort());
    }

    private ResourceItemVO toVO(ResourceItem entity) {
        ResourceItemVO vo = new ResourceItemVO();
        vo.setId(entity.getId());
        vo.setCollectionId(entity.getCollectionId());
        vo.setTitle(entity.getTitle());
        vo.setSummary(entity.getSummary());
        vo.setLinkUrl(entity.getLinkUrl());
        vo.setCoverImage(entity.getCoverImage());
        vo.setSourceName(entity.getSourceName());
        vo.setTagsText(entity.getTagsText());
        vo.setSort(entity.getSort());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}
