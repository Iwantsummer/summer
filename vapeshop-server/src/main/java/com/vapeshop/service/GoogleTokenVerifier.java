package com.vapeshop.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.Map;

/**
 * Google ID Token 验证服务
 *
 * 安全说明：
 * 真实的 Google OAuth 流程中，前端使用 Google Sign-In 获取 Google ID Token (JWT)，
 * 后端必须验证此 Token 的有效性，避免攻击者伪造身份登录。
 *
 * 验证方式：
 * 1. 解析 JWT 获取 payload（不验证签名，仅获取信息用于日志）
 * 2. 调用 Google Tokeninfo API 验证 token 有效性
 * 3. 验证 aud (audience) claim 匹配我们的 client_id
 *
 * 生产环境建议：
 * - 使用 google-auth-library 或 JJWT + Google 公开密钥进行完整签名验证
 * - 将 Google Client ID 配置在 application.yml 中
 */
@Service
public class GoogleTokenVerifier {

    private static final String GOOGLE_TOKENINFO_URL = "https://oauth2.googleapis.com/tokeninfo";

    @Value("${google.client-id:}")
    private String expectedAudience;

    private final RestTemplate restTemplate;

    public GoogleTokenVerifier() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);  // 5秒连接超时
        factory.setReadTimeout(5000);     // 5秒读取超时
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 验证 Google ID Token
     *
     * @param googleIdToken 前端传来的 Google ID Token (JWT)
     * @return 验证结果，包含 email 和 googleId (sub)
     * @throws GoogleAuthException 验证失败时抛出
     */
    public GoogleTokenInfo verify(String googleIdToken) {
        if (googleIdToken == null || googleIdToken.isBlank()) {
            throw new GoogleAuthException("Google token is required");
        }

        try {
            // 调用 Google Tokeninfo API 验证 token
            ResponseEntity<Map> response = restTemplate.postForEntity(
                GOOGLE_TOKENINFO_URL,
                null,
                Map.class,
                Map.of("access_token", googleIdToken)
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new GoogleAuthException("Invalid Google token");
            }

            Map<String, Object> tokenInfo = response.getBody();
            if (tokenInfo == null) {
                throw new GoogleAuthException("Invalid Google token response");
            }

            String email = (String) tokenInfo.get("email");
            String googleId = (String) tokenInfo.get("sub");
            String aud = (String) tokenInfo.get("aud");

            if (email == null || googleId == null) {
                throw new GoogleAuthException("Invalid token payload");
            }

            // 验证 audience（如果配置了 client-id）
            if (expectedAudience != null && !expectedAudience.isBlank() && !expectedAudience.equals(aud)) {
                throw new GoogleAuthException("Token audience mismatch");
            }

            return new GoogleTokenInfo(googleId, email);

        } catch (GoogleAuthException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleAuthException("Google token verification failed: " + e.getMessage());
        }
    }

    /**
     * 备用方案：当无法调用 Google API 时使用
     * 仅验证格式，不验证真实性（仅用于开发环境）
     *
     * @deprecated 生产环境不应使用此方法
     */
    @Deprecated
    public GoogleTokenInfo verifyFallback(String googleIdToken) {
        if (googleIdToken == null || googleIdToken.isBlank()) {
            throw new GoogleAuthException("Google token is required");
        }

        // 简单的格式验证：Google ID token 是 JWT 格式
        String[] parts = googleIdToken.split("\\.");
        if (parts.length != 3) {
            throw new GoogleAuthException("Invalid Google token format");
        }

        // 解析 payload（base64url 解码）
        try {
            String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> claims = mapper.readValue(payload, Map.class);

            String googleId = (String) claims.get("sub");
            String email = (String) claims.get("email");

            if (googleId == null || email == null) {
                throw new GoogleAuthException("Invalid token payload");
            }

            return new GoogleTokenInfo(googleId, email);

        } catch (Exception e) {
            throw new GoogleAuthException("Failed to parse token: " + e.getMessage());
        }
    }

    public static class GoogleTokenInfo {
        private final String googleId;
        private final String email;

        public GoogleTokenInfo(String googleId, String email) {
            this.googleId = googleId;
            this.email = email;
        }

        public String getGoogleId() { return googleId; }
        public String getEmail() { return email; }
    }

    public static class GoogleAuthException extends RuntimeException {
        public GoogleAuthException(String message) {
            super(message);
        }
    }
}
