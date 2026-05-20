package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.music.HomeMusicQueryRequest;
import com.example.studyblog.dto.music.HomeMusicUploadRequest;
import com.example.studyblog.service.HomeMusicService;
import com.example.studyblog.vo.music.HomeMusicVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "后台首页音乐管理")
@RestController
@RequestMapping("/api/admin/home/music")
public class AdminHomeMusicController {

    private final HomeMusicService homeMusicService;

    public AdminHomeMusicController(HomeMusicService homeMusicService) {
        this.homeMusicService = homeMusicService;
    }

    @Operation(summary = "上传首页音乐")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<HomeMusicVO> upload(@Valid @ModelAttribute HomeMusicUploadRequest request) {
        return Result.success(homeMusicService.upload(request));
    }

    @Operation(summary = "分页查询首页音乐")
    @GetMapping
    public Result<PageResult<HomeMusicVO>> page(@Valid HomeMusicQueryRequest request) {
        return Result.success(homeMusicService.getAdminPage(request));
    }

    @Operation(summary = "获取首页音乐详情")
    @GetMapping("/{id}")
    public Result<HomeMusicVO> detail(@PathVariable Long id) {
        return Result.success(homeMusicService.getAdminDetail(id));
    }

    @Operation(summary = "删除首页音乐")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        homeMusicService.delete(id);
        return Result.success();
    }
}
