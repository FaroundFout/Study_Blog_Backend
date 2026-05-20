package com.example.studyblog.vo.article;

import com.example.studyblog.vo.tag.TagVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleDetailVO {

    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String coverImage;
    private String contentMd;
    private String contentHtml;
    private Long authorId;
    private Long categoryId;
    private String categoryName;
    private String status;
    private Integer isTop;
    private Long viewCount;
    private Integer wordCount;
    private Integer sort;
    private LocalDateTime publishTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<TagVO> tags;
}
