package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.studyblog.common.config.JwtProperties;
import com.example.studyblog.common.context.LoginUserContext;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.common.exception.UnauthorizedException;
import com.example.studyblog.common.util.JwtUtil;
import com.example.studyblog.common.util.RefreshTokenUtil;
import com.example.studyblog.dto.auth.ChangePasswordRequest;
import com.example.studyblog.dto.auth.LoginRequest;
import com.example.studyblog.entity.SysUser;
import com.example.studyblog.entity.SysUserRefreshToken;
import com.example.studyblog.mapper.SysUserMapper;
import com.example.studyblog.mapper.SysUserRefreshTokenMapper;
import com.example.studyblog.service.AuthService;
import com.example.studyblog.vo.auth.AdminUserVO;
import com.example.studyblog.vo.auth.AuthSessionResult;
import com.example.studyblog.vo.auth.LoginVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRefreshTokenMapper sysUserRefreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;

    public AuthServiceImpl(SysUserMapper sysUserMapper,
                           SysUserRefreshTokenMapper sysUserRefreshTokenMapper,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           JwtProperties jwtProperties) {
        this.sysUserMapper = sysUserMapper;
        this.sysUserRefreshTokenMapper = sysUserRefreshTokenMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.jwtProperties = jwtProperties;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthSessionResult login(LoginRequest request, String ipAddress, String userAgent) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
                .last("limit 1 for update"));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("Invalid username or password.");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException("The current account has been disabled.");
        }

        return createLoginSession(user, UUID.randomUUID().toString().replace("-", ""), ipAddress, userAgent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = UnauthorizedException.class)
    public AuthSessionResult refresh(String refreshToken, String ipAddress, String userAgent) {
        RefreshTokenUtil.RefreshTokenValue parsedToken = RefreshTokenUtil.parse(refreshToken);
        if (parsedToken == null) {
            throw new UnauthorizedException("Refresh token is missing or invalid.");
        }

        SysUserRefreshToken storedToken = sysUserRefreshTokenMapper.selectOne(new LambdaQueryWrapper<SysUserRefreshToken>()
                .eq(SysUserRefreshToken::getTokenId, parsedToken.tokenId())
                .last("limit 1"));
        if (storedToken == null) {
            throw new UnauthorizedException("Refresh token is invalid.");
        }

        // Serialize session issuance with password changes. Re-read the token with
        // a current/locking read after waiting, rather than using a stale snapshot.
        SysUser user = requireActiveUserForUpdate(storedToken.getUserId());
        storedToken = sysUserRefreshTokenMapper.selectOne(new LambdaQueryWrapper<SysUserRefreshToken>()
                .eq(SysUserRefreshToken::getTokenId, parsedToken.tokenId())
                .last("limit 1 for update"));
        if (storedToken == null) {
            throw new UnauthorizedException("Refresh token is invalid.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (storedToken.getRevokedAt() != null) {
            revokeTokenFamily(storedToken.getFamilyId(), "TOKEN_REUSE_DETECTED");
            throw new UnauthorizedException("Refresh token has already been used. Please log in again.");
        }

        if (storedToken.getExpiresAt() == null || storedToken.getExpiresAt().isBefore(now)) {
            revokeStoredToken(storedToken.getId(), "EXPIRED", null, now);
            throw new UnauthorizedException("Refresh token has expired. Please log in again.");
        }

        String expectedHash = RefreshTokenUtil.hashSecret(parsedToken.secret());
        if (!Objects.equals(expectedHash, storedToken.getTokenHash())) {
            revokeTokenFamily(storedToken.getFamilyId(), "TOKEN_REUSE_DETECTED");
            throw new UnauthorizedException("Refresh token is invalid.");
        }

        RefreshTokenUtil.RefreshTokenValue nextRefreshToken = RefreshTokenUtil.generate();
        insertRefreshToken(user.getId(), storedToken.getFamilyId(), nextRefreshToken, ipAddress, userAgent);
        revokeStoredToken(storedToken.getId(), "ROTATED", nextRefreshToken.tokenId(), now);
        return buildSessionResult(user, storedToken.getFamilyId(), nextRefreshToken.rawValue());
    }

    @Override
    public AdminUserVO getCurrentUser() {
        Long userId = LoginUserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("Not logged in.");
        }

        return toAdminUserVO(requireActiveUser(userId));
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        RefreshTokenUtil.RefreshTokenValue parsedRefreshToken = RefreshTokenUtil.parse(refreshToken);
        if (parsedRefreshToken != null) {
            SysUserRefreshToken storedToken = sysUserRefreshTokenMapper.selectOne(new LambdaQueryWrapper<SysUserRefreshToken>()
                    .eq(SysUserRefreshToken::getTokenId, parsedRefreshToken.tokenId())
                    .last("limit 1"));
            if (storedToken != null && StringUtils.hasText(storedToken.getFamilyId())) {
                revokeTokenFamily(storedToken.getFamilyId(), "LOGOUT");
                return;
            }
        }

        if (StringUtils.hasText(accessToken)) {
            try {
                revokeTokenFamily(jwtUtil.getSessionId(accessToken), "LOGOUT");
            } catch (Exception ignored) {
                // Ignore invalid or expired access tokens during logout.
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordRequest request, String accessToken, String refreshToken) {
        Long userId = LoginUserContext.getUserId();
        if (userId == null) {
            throw new UnauthorizedException("Not logged in.");
        }

        SysUser user = requireActiveUserForUpdate(userId);

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("Old password is incorrect.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("The two new passwords do not match.");
        }

        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new BusinessException("The new password cannot be the same as the old password.");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("The new password cannot be the same as the current password.");
        }

        String encodedPassword = passwordEncoder.encode(request.getNewPassword());

        int updated = sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPassword, encodedPassword));
        if (updated != 1) {
            throw new BusinessException("Failed to update password.");
        }

        LocalDateTime now = LocalDateTime.now();
        sysUserRefreshTokenMapper.update(null, new LambdaUpdateWrapper<SysUserRefreshToken>()
                .eq(SysUserRefreshToken::getUserId, userId)
                .isNull(SysUserRefreshToken::getRevokedAt)
                .set(SysUserRefreshToken::getRevokedAt, now)
                .set(SysUserRefreshToken::getRevokeReason, "PASSWORD_CHANGED")
                .set(SysUserRefreshToken::getLastUsedAt, now));
    }

    private AuthSessionResult createLoginSession(SysUser user, String familyId, String ipAddress, String userAgent) {
        RefreshTokenUtil.RefreshTokenValue refreshTokenValue = RefreshTokenUtil.generate();
        insertRefreshToken(user.getId(), familyId, refreshTokenValue, ipAddress, userAgent);
        return buildSessionResult(user, familyId, refreshTokenValue.rawValue());
    }

    private AuthSessionResult buildSessionResult(SysUser user, String familyId, String refreshToken) {
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRole(), familyId);
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(accessToken);
        loginVO.setTokenType("Bearer");
        loginVO.setExpiresIn(jwtProperties.getAccessExpireSeconds());
        loginVO.setRefreshExpiresIn(jwtProperties.getRefreshExpireSeconds());
        loginVO.setUserInfo(toAdminUserVO(user));
        return new AuthSessionResult(loginVO, refreshToken);
    }

    private void insertRefreshToken(Long userId,
                                    String familyId,
                                    RefreshTokenUtil.RefreshTokenValue tokenValue,
                                    String ipAddress,
                                    String userAgent) {
        SysUserRefreshToken refreshToken = new SysUserRefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setFamilyId(familyId);
        refreshToken.setTokenId(tokenValue.tokenId());
        refreshToken.setTokenHash(RefreshTokenUtil.hashSecret(tokenValue.secret()));
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(jwtProperties.getRefreshExpireSeconds()));
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setUserAgent(trimToLength(userAgent, 255));
        sysUserRefreshTokenMapper.insert(refreshToken);
    }

    private void revokeStoredToken(Long tokenRecordId,
                                   String revokeReason,
                                   String replacedByTokenId,
                                   LocalDateTime revokedAt) {
        sysUserRefreshTokenMapper.update(null, new LambdaUpdateWrapper<SysUserRefreshToken>()
                .eq(SysUserRefreshToken::getId, tokenRecordId)
                .isNull(SysUserRefreshToken::getRevokedAt)
                .set(SysUserRefreshToken::getRevokedAt, revokedAt)
                .set(SysUserRefreshToken::getRevokeReason, revokeReason)
                .set(SysUserRefreshToken::getReplacedByTokenId, replacedByTokenId)
                .set(SysUserRefreshToken::getLastUsedAt, revokedAt));
    }

    private void revokeTokenFamily(String familyId, String revokeReason) {
        if (!StringUtils.hasText(familyId)) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        sysUserRefreshTokenMapper.update(null, new LambdaUpdateWrapper<SysUserRefreshToken>()
                .eq(SysUserRefreshToken::getFamilyId, familyId)
                .isNull(SysUserRefreshToken::getRevokedAt)
                .set(SysUserRefreshToken::getRevokedAt, now)
                .set(SysUserRefreshToken::getRevokeReason, revokeReason)
                .set(SysUserRefreshToken::getLastUsedAt, now));
    }

    private SysUser requireActiveUser(Long userId) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .eq(SysUser::getStatus, 1)
                .last("limit 1"));
        if (user == null) {
            throw new UnauthorizedException("The current user does not exist or is disabled.");
        }
        return user;
    }

    private SysUser requireActiveUserForUpdate(Long userId) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .eq(SysUser::getStatus, 1)
                .last("limit 1 for update"));
        if (user == null) {
            throw new UnauthorizedException("The current user does not exist or is disabled.");
        }
        return user;
    }

    private String trimToLength(String value, int maxLength) {
        if (!StringUtils.hasText(value) || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private AdminUserVO toAdminUserVO(SysUser user) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setAvatar(user.getAvatar());
        return vo;
    }
}
