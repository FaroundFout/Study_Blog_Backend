package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("resource_item")
@EqualsAndHashCode(callSuper = true)
public class ResourceItem extends BaseEntity {

    private Long collectionId;
    private String title;
    private String summary;
    private String linkUrl;
    private String coverImage;
    private String sourceName;
    private String tagsText;
    private Integer sort;
}
