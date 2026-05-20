package com.example.studyblog.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "study-blog.jwt")
public class JwtProperties {

    private String secret;
    private Long accessExpireSeconds;
    private Long refreshExpireSeconds;
    private String issuer;
    private String refreshCookieName;
    private String refreshCookiePath;
    private Boolean refreshCookieSecure;
    private String refreshCookieSameSite;
}
