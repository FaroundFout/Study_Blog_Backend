package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("article")
@EqualsAndHashCode(callSuper = true)
public class Article extends BaseEntity {

    private String title;
    private String slug;
    private String summary;
    private String coverImage;
    private String contentMd;
    private String contentHtml;
    private Long authorId;
    private Long categoryId;
    private String status;
    private Integer isTop;
    private Long viewCount;
    private Integer wordCount;
    private Integer sort;
    private LocalDateTime publishTime;
}
