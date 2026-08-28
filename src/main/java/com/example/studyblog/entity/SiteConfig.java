package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("site_config")
@EqualsAndHashCode(callSuper = true)
public class SiteConfig extends BaseEntity {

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
    private String aboutPageJson;
    private String announcement;
}
