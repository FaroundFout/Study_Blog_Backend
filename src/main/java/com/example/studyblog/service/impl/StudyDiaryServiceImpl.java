package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.diary.DiaryPublicQueryRequest;
import com.example.studyblog.dto.diary.DiaryQueryRequest;
import com.example.studyblog.dto.diary.DiarySaveRequest;
import com.example.studyblog.entity.StudyDiary;
import com.example.studyblog.mapper.StudyDiaryMapper;
import com.example.studyblog.service.StudyDiaryService;
import com.example.studyblog.vo.common.ArchiveVO;
import com.example.studyblog.vo.diary.DiaryDetailVO;
import com.example.studyblog.vo.diary.DiaryListVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class StudyDiaryServiceImpl extends ServiceImpl<StudyDiaryMapper, StudyDiary> implements StudyDiaryService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DiarySaveRequest request) {
        StudyDiary entity = new StudyDiary();
        applySaveRequest(entity, request);
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DiarySaveRequest request) {
        StudyDiary entity = getByIdOrThrow(id);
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
    public DiaryDetailVO getAdminDetail(Long id) {
        return toDetailVO(getByIdOrThrow(id));
    }

    @Override
    public PageResult<DiaryListVO> getAdminPage(DiaryQueryRequest request) {
        Page<StudyDiary> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<StudyDiary>()
                        .like(StringUtils.hasText(request.getTitle()), StudyDiary::getTitle, request.getTitle())
                        .eq(StringUtils.hasText(request.getVisibility()), StudyDiary::getVisibility, request.getVisibility())
                        .ge(request.getStartDate() != null, StudyDiary::getDiaryDate, request.getStartDate())
                        .le(request.getEndDate() != null, StudyDiary::getDiaryDate, request.getEndDate())
                        .orderByDesc(StudyDiary::getDiaryDate)
                        .orderByDesc(StudyDiary::getCreatedAt));
        List<DiaryListVO> list = page.getRecords().stream().map(this::toListVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public PageResult<DiaryListVO> getPublicPage(DiaryPublicQueryRequest request) {
        Page<StudyDiary> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<StudyDiary>()
                        .eq(StudyDiary::getVisibility, "public")
                        .orderByDesc(StudyDiary::getDiaryDate)
                        .orderByDesc(StudyDiary::getCreatedAt));
        List<DiaryListVO> list = page.getRecords().stream().map(this::toListVO).toList();
        return new PageResult<>(page.getTotal(), request.getPageNum(), request.getPageSize(), list);
    }

    @Override
    public DiaryDetailVO getPublicDetail(Long id) {
        StudyDiary entity = getOne(new LambdaQueryWrapper<StudyDiary>()
                .eq(StudyDiary::getId, id)
                .eq(StudyDiary::getVisibility, "public")
                .last("limit 1"));
        if (entity == null) {
            throw new BusinessException("学习日记不存在");
        }
        return toDetailVO(entity);
    }

    @Override
    public List<ArchiveVO> getArchiveList() {
        return baseMapper.selectArchiveList();
    }

    @Override
    public List<DiaryListVO> getLatestPublic(int limit) {
        return list(new LambdaQueryWrapper<StudyDiary>()
                .eq(StudyDiary::getVisibility, "public")
                .orderByDesc(StudyDiary::getDiaryDate)
                .orderByDesc(StudyDiary::getCreatedAt)
                .last("limit " + limit)).stream().map(this::toListVO).toList();
    }

    private StudyDiary getByIdOrThrow(Long id) {
        StudyDiary entity = getById(id);
        if (entity == null) {
            throw new BusinessException("学习日记不存在");
        }
        return entity;
    }

    private void applySaveRequest(StudyDiary entity, DiarySaveRequest request) {
        entity.setDiaryDate(request.getDiaryDate());
        entity.setTitle(request.getTitle());
        entity.setContentMd(request.getContentMd());
        entity.setMood(request.getMood());
        entity.setStudyHours(request.getStudyHours());
        entity.setTagsText(request.getTagsText());
        entity.setVisibility(request.getVisibility());
    }

    private DiaryListVO toListVO(StudyDiary entity) {
        DiaryListVO vo = new DiaryListVO();
        vo.setId(entity.getId());
        vo.setDiaryDate(entity.getDiaryDate());
        vo.setTitle(entity.getTitle());
        vo.setMood(entity.getMood());
        vo.setStudyHours(entity.getStudyHours());
        vo.setTagsText(entity.getTagsText());
        vo.setVisibility(entity.getVisibility());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private DiaryDetailVO toDetailVO(StudyDiary entity) {
        DiaryDetailVO vo = new DiaryDetailVO();
        vo.setId(entity.getId());
        vo.setDiaryDate(entity.getDiaryDate());
        vo.setTitle(entity.getTitle());
        vo.setContentMd(entity.getContentMd());
        vo.setMood(entity.getMood());
        vo.setStudyHours(entity.getStudyHours());
        vo.setTagsText(entity.getTagsText());
        vo.setVisibility(entity.getVisibility());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
