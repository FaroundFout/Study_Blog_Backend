package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("friend_link")
@EqualsAndHashCode(callSuper = true)
public class FriendLink extends BaseEntity {

    private String siteName;
    private String siteUrl;
    private String avatar;
    private String description;
    private String status;
    private Integer sort;
}
