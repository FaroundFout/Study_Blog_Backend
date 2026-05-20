package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.project.ProjectQueryRequest;
import com.example.studyblog.dto.project.ProjectSaveRequest;
import com.example.studyblog.service.ProjectInfoService;
import com.example.studyblog.vo.project.ProjectDetailVO;
import com.example.studyblog.vo.project.ProjectVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "后台项目管理")
@RestController
@RequestMapping("/api/admin/projects")
public class AdminProjectController {

    private final ProjectInfoService projectInfoService;

    public AdminProjectController(ProjectInfoService projectInfoService) {
        this.projectInfoService = projectInfoService;
    }

    @Operation(summary = "新增项目")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ProjectSaveRequest request) {
        return Result.success(projectInfoService.create(request));
    }

    @Operation(summary = "修改项目")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProjectSaveRequest request) {
        projectInfoService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectInfoService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取项目详情")
    @GetMapping("/{id}")
    public Result<ProjectDetailVO> detail(@PathVariable Long id) {
        return Result.success(projectInfoService.getAdminDetail(id));
    }

    @Operation(summary = "分页查询项目")
    @GetMapping
    public Result<PageResult<ProjectVO>> page(@Valid ProjectQueryRequest request) {
        return Result.success(projectInfoService.getAdminPage(request));
    }
}
