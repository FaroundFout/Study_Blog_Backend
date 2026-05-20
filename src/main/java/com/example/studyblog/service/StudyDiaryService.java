package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.diary.DiaryPublicQueryRequest;
import com.example.studyblog.dto.diary.DiaryQueryRequest;
import com.example.studyblog.dto.diary.DiarySaveRequest;
import com.example.studyblog.vo.common.ArchiveVO;
import com.example.studyblog.vo.diary.DiaryDetailVO;
import com.example.studyblog.vo.diary.DiaryListVO;

import java.util.List;

public interface StudyDiaryService {

    Long create(DiarySaveRequest request);

    void update(Long id, DiarySaveRequest request);

    void delete(Long id);

    DiaryDetailVO getAdminDetail(Long id);

    PageResult<DiaryListVO> getAdminPage(DiaryQueryRequest request);

    PageResult<DiaryListVO> getPublicPage(DiaryPublicQueryRequest request);

    DiaryDetailVO getPublicDetail(Long id);

    List<ArchiveVO> getArchiveList();

    List<DiaryListVO> getLatestPublic(int limit);
}
