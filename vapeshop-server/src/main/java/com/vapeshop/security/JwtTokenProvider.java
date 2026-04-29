package com.vapeshop.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.admin-secret}")
    private String jwtAdminSecret;

    @Value("${jwt.admin-expiration}")
    private long jwtAdminExpiration;

    // 缓存 SigningKey 对象，避免每次调用都重新创建
    private SecretKey userSigningKey;
    private SecretKey adminSigningKey;

    // 最小密钥长度（256位 = 32字节）
    private static final int MIN_KEY_LENGTH = 32;

    private SecretKey getUserSigningKey() {
        if (userSigningKey == null) {
            validateKeyLength(jwtSecret, "JWT");
            userSigningKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        }
        return userSigningKey;
    }

    private SecretKey getAdminSigningKey() {
        if (adminSigningKey == null) {
            validateKeyLength(jwtAdminSecret, "JWT Admin");
            adminSigningKey = Keys.hmacShaKeyFor(jwtAdminSecret.getBytes(StandardCharsets.UTF_8));
        }
        return adminSigningKey;
    }

    /**
     * 验证密钥长度是否满足 HMAC-SHA 要求（至少 256 位）
     */
    private void validateKeyLength(String secret, String keyType) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(keyType + " secret must not be empty");
        }
        if (secret.getBytes(StandardCharsets.UTF_8).length < MIN_KEY_LENGTH) {
            throw new IllegalStateException(keyType + " secret must be at least " + MIN_KEY_LENGTH + " bytes (256 bits) for HMAC-SHA");
        }
    }

    // 用户 Token - 基础版本（无密码修改时间，用于兼容）
    public String generateUserToken(Long userId, String email) {
        return generateUserToken(userId, email, null);
    }

    // 用户 Token - 完整版本
    public String generateUserToken(Long userId, String email, LocalDateTime passwordChangedAt) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        var builder = Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("type", "user")
                .issuedAt(now)
                .expiration(expiryDate);

        // 如果有密码修改时间，加入 token 用于后续验证
        if (passwordChangedAt != null) {
            Date pwdChangedDate = Date.from(passwordChangedAt.atZone(ZoneId.systemDefault()).toInstant());
            builder.claim("pwdChangedAt", pwdChangedDate.getTime());
        }

        return builder.signWith(getUserSigningKey()).compact();
    }

    // 管理员 Token - 基础版本
    public String generateAdminToken(Long adminId, String username) {
        return generateAdminToken(adminId, username, null);
    }

    // 管理员 Token - 完整版本
    public String generateAdminToken(Long adminId, String username, LocalDateTime passwordChangedAt) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtAdminExpiration);

        var builder = Jwts.builder()
                .subject(adminId.toString())
                .claim("username", username)
                .claim("type", "admin")
                .issuedAt(now)
                .expiration(expiryDate);

        if (passwordChangedAt != null) {
            Date pwdChangedDate = Date.from(passwordChangedAt.atZone(ZoneId.systemDefault()).toInstant());
            builder.claim("pwdChangedAt", pwdChangedDate.getTime());
        }

        return builder.signWith(getAdminSigningKey()).compact();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getUserSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    public Long getAdminIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getAdminSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 获取 Token 中包含的密码修改时间（如果有）
     */
    public LocalDateTime getPasswordChangedAtFromToken(String token, boolean isAdmin) {
        Claims claims = isAdmin
                ? Jwts.parser().verifyWith(getAdminSigningKey()).build().parseSignedClaims(token).getPayload()
                : Jwts.parser().verifyWith(getUserSigningKey()).build().parseSignedClaims(token).getPayload();

        Object pwdChangedAt = claims.get("pwdChangedAt");
        if (pwdChangedAt == null) {
            return null;
        }
        long timestamp = ((Number) pwdChangedAt).longValue();
        return LocalDateTime.ofInstant(new Date(timestamp).toInstant(), ZoneId.systemDefault());
    }

    public boolean validateUserToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getUserSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean validateAdminToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getAdminSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
