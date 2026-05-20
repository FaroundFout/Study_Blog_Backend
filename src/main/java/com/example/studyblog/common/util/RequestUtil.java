package com.example.studyblog.common.util;

import com.example.studyblog.common.constant.SecurityConstants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

public final class RequestUtil {

    private static final String LEGACY_AUTH_HEADER = "BearerAuth";
    private static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";
    private static final String HEADER_X_REAL_IP = "X-Real-IP";

    private RequestUtil() {
    }

    public static String getBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(SecurityConstants.AUTHORIZATION);
        if (authorization == null || authorization.isBlank()) {
            authorization = request.getHeader(LEGACY_AUTH_HEADER);
        }
        if (authorization == null || !authorization.startsWith(SecurityConstants.BEARER_PREFIX)) {
            return null;
        }
        return authorization.substring(SecurityConstants.BEARER_PREFIX.length());
    }

    public static String getCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length == 0) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    public static String getClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader(HEADER_X_FORWARDED_FOR);
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }

        String realIp = request.getHeader(HEADER_X_REAL_IP);
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }
}
