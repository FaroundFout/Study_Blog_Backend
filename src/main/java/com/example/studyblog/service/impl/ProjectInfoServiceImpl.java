package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.project.ProjectPublicQueryRequest;
import com.example.studyblog.dto.project.ProjectQueryRequest;
import com.example.studyblog.dto.project.ProjectSaveRequest;
import com.example.studyblog.entity.ProjectInfo;
import com.example.studyblog.mapper.ProjectInfoMapper;
import com.example.studyblog.service.ProjectInfoService;
import com.example.studyblog.vo.project.ProjectDetailVO;
import com.example.studyblog.vo.project.ProjectVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ProjectInfoServiceImpl extends ServiceImpl<ProjectInfoMapper, ProjectInfo> implements ProjectInfoService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProjectSaveRequest request) {
        checkSlugUnique(request.getSlug(), null);
        ProjectInfo entity = new ProjectInfo();
        applySaveRequest(entity, request);
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ProjectSaveRequest request) {
        ProjectInfo entity = getByIdOrThrow(id);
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
    public ProjectDetailVO getAdminDetail(Long id) {
        return toDetailVO(getByIdOrThrow(id));
    }

    @Override
    public PageResult<ProjectVO> getAdminPage(ProjectQueryRequest request) {
        Page<ProjectInfo> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<ProjectInfo>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(ProjectInfo::getName, request.getKeyword())
                                        .or()
                                        .like(ProjectInfo::getSummary, request.getKeyword()))
                        .eq(StringUtils.hasText(request.getStatus()), ProjectInfo::getStatus, request.getStatus())
                        .eq(request.getIsFeatured() != null, ProjectInfo::getIsFeatured, request.getIsFeatured())
                        .orderByDesc(ProjectInfo::getIsFeatured)
                        .orderByAsc(ProjectInfo::getSort)
                        .orderByDesc(ProjectInfo::getCreatedAt));
        List<ProjectVO> list = page.getRecords().stream().map(this::toListVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public PageResult<ProjectVO> getPublicPage(ProjectPublicQueryRequest request) {
        Page<ProjectInfo> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<ProjectInfo>()
                        .eq(request.getIsFeatured() != null, ProjectInfo::getIsFeatured, request.getIsFeatured())
                        .orderByDesc(ProjectInfo::getIsFeatured)
                        .orderByAsc(ProjectInfo::getSort)
                        .orderByDesc(ProjectInfo::getCreatedAt));
        List<ProjectVO> list = page.getRecords().stream().map(this::toListVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public ProjectDetailVO getPublicDetailById(Long id) {
        return toDetailVO(getByIdOrThrow(id));
    }

    @Override
    public ProjectDetailVO getPublicDetailBySlug(String slug) {
        ProjectInfo entity = getOne(new LambdaQueryWrapper<ProjectInfo>()
                .eq(ProjectInfo::getSlug, slug)
                .last("limit 1"));
        if (entity == null) {
            throw new BusinessException("项目不存在");
        }
        return toDetailVO(entity);
    }

    @Override
    public List<ProjectVO> getFeaturedList(int limit) {
        return list(new LambdaQueryWrapper<ProjectInfo>()
                .eq(ProjectInfo::getIsFeatured, 1)
                .orderByAsc(ProjectInfo::getSort)
                .orderByDesc(ProjectInfo::getCreatedAt)
                .last("limit " + limit)).stream().map(this::toListVO).toList();
    }

    private void checkSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<ProjectInfo> wrapper = new LambdaQueryWrapper<ProjectInfo>().eq(ProjectInfo::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(ProjectInfo::getId, excludeId);
        }
        Long count = baseMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("项目 slug 已存在");
        }
    }

    private ProjectInfo getByIdOrThrow(Long id) {
        ProjectInfo entity = getById(id);
        if (entity == null) {
            throw new BusinessException("项目不存在");
        }
        return entity;
    }

    private void applySaveRequest(ProjectInfo entity, ProjectSaveRequest request) {
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        entity.setSummary(request.getSummary());
        entity.setDescriptionMd(request.getDescriptionMd());
        entity.setTechStack(request.getTechStack());
        entity.setGithubUrl(request.getGithubUrl());
        entity.setDemoUrl(request.getDemoUrl());
        entity.setCoverImage(request.getCoverImage());
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setStatus(request.getStatus());
        entity.setSort(request.getSort());
        entity.setIsFeatured(request.getIsFeatured());
    }

    private ProjectVO toListVO(ProjectInfo entity) {
        ProjectVO vo = new ProjectVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setSlug(entity.getSlug());
        vo.setSummary(entity.getSummary());
        vo.setTechStack(entity.getTechStack());
        vo.setGithubUrl(entity.getGithubUrl());
        vo.setDemoUrl(entity.getDemoUrl());
        vo.setCoverImage(entity.getCoverImage());
        vo.setStartDate(entity.getStartDate());
        vo.setEndDate(entity.getEndDate());
        vo.setStatus(entity.getStatus());
        vo.setSort(entity.getSort());
        vo.setIsFeatured(entity.getIsFeatured());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private ProjectDetailVO toDetailVO(ProjectInfo entity) {
        ProjectDetailVO vo = new ProjectDetailVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setSlug(entity.getSlug());
        vo.setSummary(entity.getSummary());
        vo.setDescriptionMd(entity.getDescriptionMd());
        vo.setTechStack(entity.getTechStack());
        vo.setGithubUrl(entity.getGithubUrl());
        vo.setDemoUrl(entity.getDemoUrl());
        vo.setCoverImage(entity.getCoverImage());
        vo.setStartDate(entity.getStartDate());
        vo.setEndDate(entity.getEndDate());
        vo.setStatus(entity.getStatus());
        vo.setSort(entity.getSort());
        vo.setIsFeatured(entity.getIsFeatured());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
