package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.service.FriendLinkService;
import com.example.studyblog.vo.friendlink.FriendLinkVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公开友链")
@RestController
@RequestMapping("/api/public/friend-links")
public class PublicFriendLinkController {

    private final FriendLinkService friendLinkService;

    public PublicFriendLinkController(FriendLinkService friendLinkService) {
        this.friendLinkService = friendLinkService;
    }

    @Operation(summary = "获取已审核通过的友链列表")
    @GetMapping
    public Result<List<FriendLinkVO>> list() {
        return Result.success(friendLinkService.getApprovedList());
    }
}
