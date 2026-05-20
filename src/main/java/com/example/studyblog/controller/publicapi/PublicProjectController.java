package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.project.ProjectPublicQueryRequest;
import com.example.studyblog.service.ProjectInfoService;
import com.example.studyblog.vo.project.ProjectDetailVO;
import com.example.studyblog.vo.project.ProjectVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "公开项目接口")
@RestController
@RequestMapping("/api/public/projects")
public class PublicProjectController {

    private final ProjectInfoService projectInfoService;

    public PublicProjectController(ProjectInfoService projectInfoService) {
        this.projectInfoService = projectInfoService;
    }

    @Operation(summary = "分页获取项目列表")
    @GetMapping
    public Result<PageResult<ProjectVO>> page(@Valid ProjectPublicQueryRequest request) {
        return Result.success(projectInfoService.getPublicPage(request));
    }

    @Operation(summary = "根据 slug 获取项目详情")
    @GetMapping("/slug/{slug}")
    public Result<ProjectDetailVO> detailBySlug(@PathVariable String slug) {
        return Result.success(projectInfoService.getPublicDetailBySlug(slug));
    }

    @Operation(summary = "根据 ID 获取项目详情")
    @GetMapping("/{id}")
    public Result<ProjectDetailVO> detail(@PathVariable Long id) {
        return Result.success(projectInfoService.getPublicDetailById(id));
    }
}
