package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.service.SiteConfigService;
import com.example.studyblog.vo.site.SiteInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "公开站点信息")
@RestController
@RequestMapping("/api/public")
public class PublicSiteController {

    private final SiteConfigService siteConfigService;

    public PublicSiteController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    @Operation(summary = "获取站点信息")
    @GetMapping("/site-info")
    public Result<SiteInfoVO> getSiteInfo() {
        return Result.success(siteConfigService.getSiteInfo());
    }
}
