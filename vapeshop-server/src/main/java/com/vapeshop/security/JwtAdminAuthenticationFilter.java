package com.vapeshop.security;

import com.vapeshop.entity.Admin;
import com.vapeshop.repository.AdminRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;

@Component
public class JwtAdminAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final AdminRepository adminRepository;

    public JwtAdminAuthenticationFilter(JwtTokenProvider tokenProvider, AdminRepository adminRepository) {
        this.tokenProvider = tokenProvider;
        this.adminRepository = adminRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Only process /api/admin/** requests
        if (!request.getRequestURI().startsWith("/api/admin")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateAdminToken(jwt)) {
                Long adminId = tokenProvider.getAdminIdFromToken(jwt);
                Admin admin = adminRepository.findById(adminId).orElse(null);

                if (admin != null) {
                    // 验证 Token 是否在密码修改前签发
                    if (isTokenIssuedBeforePasswordChange(jwt, admin)) {
                        // Token 在密码修改前签发，拒绝认证
                        SecurityContextHolder.clearContext();
                        filterChain.doFilter(request, response);
                        return;
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    admin,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
                            );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception ex) {
            logger.error("Could not set admin authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 检查 Token 是否在密码修改之前签发
     */
    private boolean isTokenIssuedBeforePasswordChange(String jwt, Admin admin) {
        LocalDateTime passwordChangedAt = admin.getPasswordChangedAt();
        if (passwordChangedAt == null) {
            return false;
        }

        LocalDateTime tokenIssuedAt = tokenProvider.getPasswordChangedAtFromToken(jwt, true);
        if (tokenIssuedAt == null) {
            return true;
        }

        return tokenIssuedAt.isBefore(passwordChangedAt);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
