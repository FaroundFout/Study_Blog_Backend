package com.example.studyblog.vo.friendlink;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendLinkVO {

    private Long id;
    private String siteName;
    private String siteUrl;
    private String avatar;
    private String description;
    private String status;
    private Integer sort;
    private LocalDateTime createdAt;
}
