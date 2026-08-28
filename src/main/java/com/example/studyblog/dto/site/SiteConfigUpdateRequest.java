package com.example.studyblog.dto.site;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @Size(max = 20000, message = "关于页结构化配置不能超过 20000 个字符")
    private String aboutPageJson;

    private String announcement;
}
