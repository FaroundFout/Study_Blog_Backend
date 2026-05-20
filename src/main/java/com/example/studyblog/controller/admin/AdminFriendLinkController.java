package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.friendlink.FriendLinkQueryRequest;
import com.example.studyblog.dto.friendlink.FriendLinkSaveRequest;
import com.example.studyblog.service.FriendLinkService;
import com.example.studyblog.vo.friendlink.FriendLinkVO;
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
@Tag(name = "后台友链管理")
@RestController
@RequestMapping("/api/admin/friend-links")
public class AdminFriendLinkController {

    private final FriendLinkService friendLinkService;

    public AdminFriendLinkController(FriendLinkService friendLinkService) {
        this.friendLinkService = friendLinkService;
    }

    @Operation(summary = "新增友链")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody FriendLinkSaveRequest request) {
        return Result.success(friendLinkService.create(request));
    }

    @Operation(summary = "修改友链")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody FriendLinkSaveRequest request) {
        friendLinkService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除友链")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        friendLinkService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取友链详情")
    @GetMapping("/{id}")
    public Result<FriendLinkVO> detail(@PathVariable Long id) {
        return Result.success(friendLinkService.getDetail(id));
    }

    @Operation(summary = "分页查询友链")
    @GetMapping
    public Result<PageResult<FriendLinkVO>> page(@Valid FriendLinkQueryRequest request) {
        return Result.success(friendLinkService.getAdminPage(request));
    }
}
