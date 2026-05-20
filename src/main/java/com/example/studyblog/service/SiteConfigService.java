package com.example.studyblog.service;

import com.example.studyblog.dto.site.SiteConfigUpdateRequest;
import com.example.studyblog.vo.site.SiteInfoVO;

public interface SiteConfigService {

    SiteInfoVO getSiteInfo();

    void update(SiteConfigUpdateRequest request);
}
