package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.service.HomeMusicService;
import com.example.studyblog.vo.music.HomeMusicVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "公开首页音乐")
@RestController
@RequestMapping("/api/public/home/music")
public class PublicHomeMusicController {

    private final HomeMusicService homeMusicService;

    public PublicHomeMusicController(HomeMusicService homeMusicService) {
        this.homeMusicService = homeMusicService;
    }

    @Operation(summary = "获取首页当前音乐")
    @GetMapping("/current")
    public Result<HomeMusicVO> getCurrentMusic() {
        return Result.success(homeMusicService.getCurrentPublished());
    }

    @Operation(summary = "首页音乐播放次数加一")
    @PostMapping("/{id}/play")
    public Result<HomeMusicVO> incrementPlayCount(@PathVariable Long id) {
        return Result.success(homeMusicService.incrementPlayCount(id));
    }

    @Operation(summary = "首页音乐点赞次数加一")
    @PostMapping("/{id}/like")
    public Result<HomeMusicVO> incrementLikeCount(@PathVariable Long id) {
        return Result.success(homeMusicService.incrementLikeCount(id));
    }
}
