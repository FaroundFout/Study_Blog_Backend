package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.resource.ResourceItemQueryRequest;
import com.example.studyblog.dto.resource.ResourceItemSaveRequest;
import com.example.studyblog.service.ResourceItemService;
import com.example.studyblog.vo.resource.ResourceItemVO;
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
@Tag(name = "后台资源项")
@RestController
@RequestMapping("/api/admin/resource-items")
public class AdminResourceItemController {

    private final ResourceItemService resourceItemService;

    public AdminResourceItemController(ResourceItemService resourceItemService) {
        this.resourceItemService = resourceItemService;
    }

    @Operation(summary = "新增资源项")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ResourceItemSaveRequest request) {
        return Result.success(resourceItemService.create(request));
    }

    @Operation(summary = "修改资源项")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ResourceItemSaveRequest request) {
        resourceItemService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除资源项")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resourceItemService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取资源项详情")
    @GetMapping("/{id}")
    public Result<ResourceItemVO> detail(@PathVariable Long id) {
        return Result.success(resourceItemService.getDetail(id));
    }

    @Operation(summary = "分页查询资源项")
    @GetMapping
    public Result<PageResult<ResourceItemVO>> page(@Valid ResourceItemQueryRequest request) {
        return Result.success(resourceItemService.getAdminPage(request));
    }
}
