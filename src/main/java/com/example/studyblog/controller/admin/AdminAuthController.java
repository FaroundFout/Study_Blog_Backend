package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.common.config.JwtProperties;
import com.example.studyblog.common.config.RefreshTokenCookieManager;
import com.example.studyblog.common.util.RequestUtil;
import com.example.studyblog.dto.auth.ChangePasswordRequest;
import com.example.studyblog.dto.auth.LoginRequest;
import com.example.studyblog.service.AuthService;
import com.example.studyblog.vo.auth.AdminUserVO;
import com.example.studyblog.vo.auth.AuthSessionResult;
import com.example.studyblog.vo.auth.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin Auth")
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AuthService authService;
    private final JwtProperties jwtProperties;
    private final RefreshTokenCookieManager refreshTokenCookieManager;

    public AdminAuthController(AuthService authService,
                               JwtProperties jwtProperties,
                               RefreshTokenCookieManager refreshTokenCookieManager) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
        this.refreshTokenCookieManager = refreshTokenCookieManager;
    }

    @Operation(summary = "Admin login")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request,
                                 HttpServletRequest httpServletRequest,
                                 HttpServletResponse httpServletResponse) {
        AuthSessionResult sessionResult = authService.login(
                request,
                RequestUtil.getClientIp(httpServletRequest),
                httpServletRequest.getHeader("User-Agent"));
        refreshTokenCookieManager.writeRefreshToken(httpServletResponse, sessionResult.refreshToken());
        return Result.success(sessionResult.loginInfo());
    }

    @Operation(summary = "Refresh access token")
    @PostMapping("/refresh")
    public Result<LoginVO> refresh(HttpServletRequest httpServletRequest,
                                   HttpServletResponse httpServletResponse) {
        try {
            String refreshToken = RequestUtil.getCookieValue(httpServletRequest, jwtProperties.getRefreshCookieName());
            AuthSessionResult sessionResult = authService.refresh(
                    refreshToken,
                    RequestUtil.getClientIp(httpServletRequest),
                    httpServletRequest.getHeader("User-Agent"));
            refreshTokenCookieManager.writeRefreshToken(httpServletResponse, sessionResult.refreshToken());
            return Result.success(sessionResult.loginInfo());
        } catch (RuntimeException ex) {
            refreshTokenCookieManager.clearRefreshToken(httpServletResponse);
            throw ex;
        }
    }

    @Operation(summary = "Get current admin")
    @GetMapping("/me")
    public Result<AdminUserVO> me() {
        return Result.success(authService.getCurrentUser());
    }

    @Operation(summary = "Admin logout")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(
                RequestUtil.getBearerToken(request),
                RequestUtil.getCookieValue(request, jwtProperties.getRefreshCookieName()));
        refreshTokenCookieManager.clearRefreshToken(response);
        return Result.success();
    }

    @Operation(summary = "Admin change Password")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                 HttpServletRequest httpServletRequest,
                                 HttpServletResponse httpServletResponse) {
        authService.changePassword(
                request,
                RequestUtil.getBearerToken(httpServletRequest),
                RequestUtil.getCookieValue(httpServletRequest, jwtProperties.getRefreshCookieName())
        );
        refreshTokenCookieManager.clearRefreshToken(httpServletResponse);
        return Result.success();
    }
}
