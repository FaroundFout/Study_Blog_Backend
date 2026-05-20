package com.example.studyblog.dto.friendlink;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FriendLinkSaveRequest {

    @NotBlank(message = "站点名称不能为空")
    private String siteName;

    @NotBlank(message = "站点链接不能为空")
    private String siteUrl;

    private String avatar;
    private String description;

    @NotBlank(message = "友链状态不能为空")
    private String status;

    private Integer sort = 0;
}
