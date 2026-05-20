package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.site.SiteConfigUpdateRequest;
import com.example.studyblog.service.SiteConfigService;
import com.example.studyblog.vo.site.SiteInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台站点配置")
@RestController
@RequestMapping("/api/admin/site-config")
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    public AdminSiteConfigController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    @Operation(summary = "获取站点配置")
    @GetMapping
    public Result<SiteInfoVO> getSiteConfig() {
        return Result.success(siteConfigService.getSiteInfo());
    }

    @Operation(summary = "更新站点配置")
    @PutMapping
    public Result<Void> updateSiteConfig(@Valid @RequestBody SiteConfigUpdateRequest request) {
        siteConfigService.update(request);
        return Result.success();
    }
}
