package com.example.studyblog.common.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.studyblog.common.context.LoginUserContext;
import com.example.studyblog.common.context.UserSession;
import com.example.studyblog.common.exception.UnauthorizedException;
import com.example.studyblog.common.util.JwtUtil;
import com.example.studyblog.common.util.RequestUtil;
import com.example.studyblog.entity.SysUser;
import com.example.studyblog.entity.SysUserRefreshToken;
import com.example.studyblog.mapper.SysUserMapper;
import com.example.studyblog.mapper.SysUserRefreshTokenMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final SysUserMapper sysUserMapper;
    private final SysUserRefreshTokenMapper sysUserRefreshTokenMapper;

    public AuthInterceptor(JwtUtil jwtUtil,
                           SysUserMapper sysUserMapper,
                           SysUserRefreshTokenMapper sysUserRefreshTokenMapper) {
        this.jwtUtil = jwtUtil;
        this.sysUserMapper = sysUserMapper;
        this.sysUserRefreshTokenMapper = sysUserRefreshTokenMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return true;
        }

        String token = RequestUtil.getBearerToken(request);
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Access token is missing.");
        }

        try {
            Claims claims = jwtUtil.parseAccessToken(token);
            Long userId = claims.get("userId", Long.class);
            String sessionId = claims.get("sessionId", String.class);

            SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getId, userId)
                    .eq(SysUser::getStatus, 1)
                    .last("limit 1"));
            if (sysUser == null) {
                throw new UnauthorizedException("The current user does not exist or is disabled.");
            }

            Long activeSessionCount = sysUserRefreshTokenMapper.selectCount(new LambdaQueryWrapper<SysUserRefreshToken>()
                    .eq(SysUserRefreshToken::getUserId, userId)
                    .eq(SysUserRefreshToken::getFamilyId, sessionId)
                    .isNull(SysUserRefreshToken::getRevokedAt)
                    .gt(SysUserRefreshToken::getExpiresAt, LocalDateTime.now()));
            if (activeSessionCount == null || activeSessionCount == 0) {
                throw new UnauthorizedException("The login session has expired.");
            }

            LoginUserContext.set(new UserSession(sysUser.getId(), sysUser.getUsername(), sysUser.getRole()));
            return true;
        } catch (ExpiredJwtException ex) {
            throw new UnauthorizedException("Access token expired.");
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Access token is invalid.");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUserContext.clear();
    }
}
