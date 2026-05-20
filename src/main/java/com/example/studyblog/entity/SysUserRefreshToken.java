package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("sys_user_refresh_token")
@EqualsAndHashCode(callSuper = true)
public class SysUserRefreshToken extends BaseEntity {

    private Long userId;
    private String tokenId;
    private String familyId;
    private String tokenHash;
    private LocalDateTime expiresAt;
    private LocalDateTime lastUsedAt;
    private LocalDateTime revokedAt;
    private String revokeReason;
    private String replacedByTokenId;
    private String userAgent;
    private String ipAddress;
}
