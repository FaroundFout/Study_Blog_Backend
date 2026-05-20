package com.example.studyblog.vo.home;

import com.example.studyblog.vo.article.ArticleListVO;
import com.example.studyblog.vo.diary.DiaryListVO;
import com.example.studyblog.vo.friendlink.FriendLinkVO;
import com.example.studyblog.vo.project.ProjectVO;
import com.example.studyblog.vo.resource.ResourceCollectionVO;
import com.example.studyblog.vo.site.SiteInfoVO;
import lombok.Data;

import java.util.List;

@Data
public class HomeVO {

    private SiteInfoVO siteInfo;
    private List<ArticleListVO> latestArticles;
    private List<DiaryListVO> latestDiaries;
    private List<ProjectVO> featuredProjects;
    private List<ResourceCollectionVO> resourceCollections;
    private List<FriendLinkVO> friendLinks;
}
