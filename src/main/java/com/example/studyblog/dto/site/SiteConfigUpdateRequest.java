package com.example.studyblog.dto.site;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SiteConfigUpdateRequest {

    @NotBlank(message = "站点名称不能为空")
    private String siteName;

    private String siteSubtitle;
    private String homeBrandLabel;
    private String homeIntroText;
    private String logo;
    private String avatar;
    private String githubUrl;
    private String bilibiliUrl;
    private String xiaohongshuUrl;
    private String email;
    private String aboutMeMd;
    private String announcement;
}
