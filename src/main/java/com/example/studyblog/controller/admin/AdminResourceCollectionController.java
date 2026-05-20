package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.resource.ResourceCollectionQueryRequest;
import com.example.studyblog.dto.resource.ResourceCollectionSaveRequest;
import com.example.studyblog.service.ResourceCollectionService;
import com.example.studyblog.vo.resource.ResourceCollectionVO;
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
@Tag(name = "后台资源分组")
@RestController
@RequestMapping("/api/admin/resource-collections")
public class AdminResourceCollectionController {

    private final ResourceCollectionService resourceCollectionService;

    public AdminResourceCollectionController(ResourceCollectionService resourceCollectionService) {
        this.resourceCollectionService = resourceCollectionService;
    }

    @Operation(summary = "新增资源分组")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ResourceCollectionSaveRequest request) {
        return Result.success(resourceCollectionService.create(request));
    }

    @Operation(summary = "修改资源分组")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ResourceCollectionSaveRequest request) {
        resourceCollectionService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除资源分组")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resourceCollectionService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取资源分组详情")
    @GetMapping("/{id}")
    public Result<ResourceCollectionVO> detail(@PathVariable Long id) {
        return Result.success(resourceCollectionService.getDetail(id));
    }

    @Operation(summary = "分页查询资源分组")
    @GetMapping
    public Result<PageResult<ResourceCollectionVO>> page(@Valid ResourceCollectionQueryRequest request) {
        return Result.success(resourceCollectionService.getAdminPage(request));
    }
}
