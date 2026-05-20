package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("home_music")
@EqualsAndHashCode(callSuper = true)
public class HomeMusic extends BaseEntity {

    private String title;
    private String artist;
    private String coverUrl;
    private String ossObjectKey;
    private String fileUrl;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private Integer durationSeconds;
    private Long playCount;
    private Long likeCount;
    private String status;
}
