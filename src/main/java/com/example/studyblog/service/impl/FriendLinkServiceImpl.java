package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.friendlink.FriendLinkQueryRequest;
import com.example.studyblog.dto.friendlink.FriendLinkSaveRequest;
import com.example.studyblog.entity.FriendLink;
import com.example.studyblog.mapper.FriendLinkMapper;
import com.example.studyblog.service.FriendLinkService;
import com.example.studyblog.vo.friendlink.FriendLinkVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class FriendLinkServiceImpl extends ServiceImpl<FriendLinkMapper, FriendLink> implements FriendLinkService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(FriendLinkSaveRequest request) {
        FriendLink entity = new FriendLink();
        applySaveRequest(entity, request);
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, FriendLinkSaveRequest request) {
        FriendLink entity = getByIdOrThrow(id);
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
    public FriendLinkVO getDetail(Long id) {
        return toVO(getByIdOrThrow(id));
    }

    @Override
    public PageResult<FriendLinkVO> getAdminPage(FriendLinkQueryRequest request) {
        Page<FriendLink> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<FriendLink>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(FriendLink::getSiteName, request.getKeyword())
                                        .or()
                                        .like(FriendLink::getDescription, request.getKeyword()))
                        .eq(StringUtils.hasText(request.getStatus()), FriendLink::getStatus, request.getStatus())
                        .orderByAsc(FriendLink::getSort)
                        .orderByDesc(FriendLink::getCreatedAt));
        List<FriendLinkVO> list = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public List<FriendLinkVO> getApprovedList() {
        return list(new LambdaQueryWrapper<FriendLink>()
                .eq(FriendLink::getStatus, "approved")
                .orderByAsc(FriendLink::getSort)
                .orderByDesc(FriendLink::getCreatedAt)).stream().map(this::toVO).toList();
    }

    private FriendLink getByIdOrThrow(Long id) {
        FriendLink entity = getById(id);
        if (entity == null) {
            throw new BusinessException("友链不存在");
        }
        return entity;
    }

    private void applySaveRequest(FriendLink entity, FriendLinkSaveRequest request) {
        entity.setSiteName(request.getSiteName());
        entity.setSiteUrl(request.getSiteUrl());
        entity.setAvatar(request.getAvatar());
        entity.setDescription(request.getDescription());
        entity.setStatus(request.getStatus());
        entity.setSort(request.getSort());
    }

    private FriendLinkVO toVO(FriendLink entity) {
        FriendLinkVO vo = new FriendLinkVO();
        vo.setId(entity.getId());
        vo.setSiteName(entity.getSiteName());
        vo.setSiteUrl(entity.getSiteUrl());
        vo.setAvatar(entity.getAvatar());
        vo.setDescription(entity.getDescription());
        vo.setStatus(entity.getStatus());
        vo.setSort(entity.getSort());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}
