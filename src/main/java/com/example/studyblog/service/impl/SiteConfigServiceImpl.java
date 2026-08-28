package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.dto.site.SiteConfigUpdateRequest;
import com.example.studyblog.entity.SiteConfig;
import com.example.studyblog.mapper.SiteConfigMapper;
import com.example.studyblog.service.SiteConfigService;
import com.example.studyblog.vo.site.SiteInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SiteConfigServiceImpl extends ServiceImpl<SiteConfigMapper, SiteConfig> implements SiteConfigService {

    @Override
    public SiteInfoVO getSiteInfo() {
        SiteConfig entity = getOne(new LambdaQueryWrapper<SiteConfig>().orderByAsc(SiteConfig::getId).last("limit 1"));
        if (entity == null) {
            return new SiteInfoVO();
        }
        return toVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SiteConfigUpdateRequest request) {
        SiteConfig entity = getOne(new LambdaQueryWrapper<SiteConfig>().orderByAsc(SiteConfig::getId).last("limit 1"));
        if (entity == null) {
            entity = new SiteConfig();
        }
        entity.setSiteName(request.getSiteName());
        entity.setSiteSubtitle(request.getSiteSubtitle());
        entity.setHomeBrandLabel(request.getHomeBrandLabel());
        entity.setHomeIntroText(request.getHomeIntroText());
        entity.setLogo(request.getLogo());
        entity.setAvatar(request.getAvatar());
        entity.setGithubUrl(request.getGithubUrl());
        entity.setBilibiliUrl(request.getBilibiliUrl());
        entity.setXiaohongshuUrl(request.getXiaohongshuUrl());
        entity.setEmail(request.getEmail());
        entity.setAboutMeMd(request.getAboutMeMd());
        entity.setAboutPageJson(request.getAboutPageJson());
        entity.setAnnouncement(request.getAnnouncement());
        if (entity.getId() == null) {
            save(entity);
        } else {
            updateById(entity);
        }
    }

    private SiteInfoVO toVO(SiteConfig entity) {
        SiteInfoVO vo = new SiteInfoVO();
        vo.setId(entity.getId());
        vo.setSiteName(entity.getSiteName());
        vo.setSiteSubtitle(entity.getSiteSubtitle());
        vo.setHomeBrandLabel(entity.getHomeBrandLabel());
        vo.setHomeIntroText(entity.getHomeIntroText());
        vo.setLogo(entity.getLogo());
        vo.setAvatar(entity.getAvatar());
        vo.setGithubUrl(entity.getGithubUrl());
        vo.setBilibiliUrl(entity.getBilibiliUrl());
        vo.setXiaohongshuUrl(entity.getXiaohongshuUrl());
        vo.setEmail(entity.getEmail());
        vo.setAboutMeMd(entity.getAboutMeMd());
        vo.setAboutPageJson(entity.getAboutPageJson());
        vo.setAnnouncement(entity.getAnnouncement());
        return vo;
    }
}
