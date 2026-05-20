package com.example.studyblog.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

public final class RefreshTokenUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final HexFormat HEX_FORMAT = HexFormat.of();

    private RefreshTokenUtil() {
    }

    public static RefreshTokenValue generate() {
        String tokenId = UUID.randomUUID().toString().replace("-", "");
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String secret = URL_ENCODER.encodeToString(bytes);
        return new RefreshTokenValue(tokenId, secret);
    }

    public static RefreshTokenValue parse(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return null;
        }

        String[] parts = rawToken.split("\\.", 2);
        if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
            return null;
        }

        return new RefreshTokenValue(parts[0], parts[1]);
    }

    public static String hashSecret(String secret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(secret.getBytes(StandardCharsets.UTF_8));
            return HEX_FORMAT.formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available.", ex);
        }
    }

    public record RefreshTokenValue(String tokenId, String secret) {

        public String rawValue() {
            return tokenId + "." + secret;
        }
    }
}
