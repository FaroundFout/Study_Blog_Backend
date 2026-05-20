package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.service.ArticleService;
import com.example.studyblog.service.FriendLinkService;
import com.example.studyblog.service.ProjectInfoService;
import com.example.studyblog.service.ResourceCollectionService;
import com.example.studyblog.service.SiteConfigService;
import com.example.studyblog.service.StudyDiaryService;
import com.example.studyblog.vo.home.HomeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "公开首页")
@RestController
@RequestMapping("/api/public/home")
public class PublicHomeController {

    private final SiteConfigService siteConfigService;
    private final ArticleService articleService;
    private final StudyDiaryService studyDiaryService;
    private final ProjectInfoService projectInfoService;
    private final ResourceCollectionService resourceCollectionService;
    private final FriendLinkService friendLinkService;

    public PublicHomeController(SiteConfigService siteConfigService,
                                ArticleService articleService,
                                StudyDiaryService studyDiaryService,
                                ProjectInfoService projectInfoService,
                                ResourceCollectionService resourceCollectionService,
                                FriendLinkService friendLinkService) {
        this.siteConfigService = siteConfigService;
        this.articleService = articleService;
        this.studyDiaryService = studyDiaryService;
        this.projectInfoService = projectInfoService;
        this.resourceCollectionService = resourceCollectionService;
        this.friendLinkService = friendLinkService;
    }

    @Operation(summary = "获取首页聚合数据")
    @GetMapping
    public Result<HomeVO> home() {
        HomeVO homeVO = new HomeVO();
        homeVO.setSiteInfo(siteConfigService.getSiteInfo());
        homeVO.setLatestArticles(articleService.getLatestPublished(5));
        homeVO.setLatestDiaries(studyDiaryService.getLatestPublic(5));
        homeVO.setFeaturedProjects(projectInfoService.getFeaturedList(6));
        homeVO.setResourceCollections(resourceCollectionService.getPublicCollections(false));
        homeVO.setFriendLinks(friendLinkService.getApprovedList());
        return Result.success(homeVO);
    }
}
