package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.project.ProjectPublicQueryRequest;
import com.example.studyblog.dto.project.ProjectQueryRequest;
import com.example.studyblog.dto.project.ProjectSaveRequest;
import com.example.studyblog.vo.project.ProjectDetailVO;
import com.example.studyblog.vo.project.ProjectVO;

import java.util.List;

public interface ProjectInfoService {

    Long create(ProjectSaveRequest request);

    void update(Long id, ProjectSaveRequest request);

    void delete(Long id);

    ProjectDetailVO getAdminDetail(Long id);

    PageResult<ProjectVO> getAdminPage(ProjectQueryRequest request);

    PageResult<ProjectVO> getPublicPage(ProjectPublicQueryRequest request);

    ProjectDetailVO getPublicDetailById(Long id);

    ProjectDetailVO getPublicDetailBySlug(String slug);

    List<ProjectVO> getFeaturedList(int limit);
}
