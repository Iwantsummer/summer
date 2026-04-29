package com.vapeshop.security;

import com.vapeshop.entity.User;
import com.vapeshop.repository.UserRepository;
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
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 跳过公开路径，减少不必要的验证
        String path = request.getRequestURI();
        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = getJwtFromRequest(request);

            // 只处理 user token（通过验证用户密钥来判断）
            if (StringUtils.hasText(jwt) && tokenProvider.validateUserToken(jwt)) {
                Long userId = tokenProvider.getUserIdFromToken(jwt);
                User user = userRepository.findById(userId).orElse(null);

                if (user != null) {
                    // 验证 Token 是否在密码修改前签发
                    if (isTokenIssuedBeforePasswordChange(jwt, user)) {
                        // Token 在密码修改前签发，拒绝认证
                        SecurityContextHolder.clearContext();
                        filterChain.doFilter(request, response);
                        return;
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                            );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 检查 Token 是否在密码修改之前签发
     *
     * @param jwt  用户 JWT
     * @param user 用户实体（包含当前 passwordChangedAt）
     * @return true 如果 Token 在密码修改前签发（应拒绝）
     */
    private boolean isTokenIssuedBeforePasswordChange(String jwt, User user) {
        LocalDateTime passwordChangedAt = user.getPasswordChangedAt();
        if (passwordChangedAt == null) {
            // 用户从未修改过密码，允许通过
            return false;
        }

        LocalDateTime tokenIssuedAt = tokenProvider.getPasswordChangedAtFromToken(jwt, false);
        if (tokenIssuedAt == null) {
            // Token 中没有 pwdChangedAt 声明（旧 token），如果用户已修改过密码则拒绝
            return true;
        }

        // Token 签发时间早于密码修改时间，拒绝
        return tokenIssuedAt.isBefore(passwordChangedAt);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 判断是否为公开路径，这些路径不需要用户认证
     */
    private boolean isPublicPath(String path) {
        return path.equals("/api/auth/login")
            || path.equals("/api/auth/register")
            || path.equals("/api/auth/google")
            || path.startsWith("/api/products")
            || path.equals("/api/categories");
    }
}
