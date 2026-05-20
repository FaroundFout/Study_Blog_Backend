package com.example.studyblog.common.util;

import com.example.studyblog.common.config.JwtProperties;
import com.example.studyblog.common.constant.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    private final JwtProperties jwtProperties;
    private SecretKey secretKey;

    public JwtUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Long userId, String username, String role, String sessionId) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(jwtProperties.getAccessExpireSeconds());
        return Jwts.builder()
                .issuer(jwtProperties.getIssuer())
                .subject(String.valueOf(userId))
                .id(UUID.randomUUID().toString())
                .claim(SecurityConstants.CLAIM_USER_ID, userId)
                .claim(SecurityConstants.CLAIM_USERNAME, username)
                .claim(SecurityConstants.CLAIM_ROLE, role)
                .claim(SecurityConstants.CLAIM_SESSION_ID, sessionId)
                .claim(SecurityConstants.CLAIM_TOKEN_TYPE, SecurityConstants.TOKEN_TYPE_ACCESS)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(secretKey)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Claims parseAccessToken(String token) {
        Claims claims = parseToken(token);
        String tokenType = claims.get(SecurityConstants.CLAIM_TOKEN_TYPE, String.class);
        if (!SecurityConstants.TOKEN_TYPE_ACCESS.equals(tokenType)) {
            throw new JwtException("Invalid token type.");
        }
        return claims;
    }

    public Long getUserId(String token) {
        return parseAccessToken(token).get(SecurityConstants.CLAIM_USER_ID, Long.class);
    }

    public String getUsername(String token) {
        return parseAccessToken(token).get(SecurityConstants.CLAIM_USERNAME, String.class);
    }

    public String getRole(String token) {
        return parseAccessToken(token).get(SecurityConstants.CLAIM_ROLE, String.class);
    }

    public String getSessionId(String token) {
        return parseAccessToken(token).get(SecurityConstants.CLAIM_SESSION_ID, String.class);
    }

    public String getJti(String token) {
        return parseAccessToken(token).getId();
    }

    public Date getExpiration(String token) {
        return parseAccessToken(token).getExpiration();
    }
}
