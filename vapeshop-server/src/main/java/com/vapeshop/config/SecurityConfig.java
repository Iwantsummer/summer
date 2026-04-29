package com.vapeshop.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vapeshop.security.JwtAuthenticationFilter;
import com.vapeshop.security.JwtAdminAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAdminAuthenticationFilter jwtAdminAuthenticationFilter;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAdminAuthenticationFilter jwtAdminAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAdminAuthenticationFilter = jwtAdminAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 管理员登录接口（必须放在 /api/admin/** 之前）
                .requestMatchers("/api/admin/auth/login").permitAll()
                // 管理员接口（需要 ADMIN 角色）
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // 用户认证公开接口
                .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/google").permitAll()
                // 商品公开接口
                .requestMatchers("/api/products/**", "/api/categories").permitAll()
                // 支付相关公开接口（回调和通知）
                .requestMatchers(
                    "/api/payments/paypal/return",
                    "/api/payments/paypal/webhook",
                    "/api/payments/stripe/webhook"
                ).permitAll()
                // 其他接口需要登录
                .anyRequest().authenticated()
            )
            // Spring Security 异常处理 - 返回 JSON 格式错误响应
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setContentType("application/json");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    Map<String, Object> body = new HashMap<>();
                    body.put("code", 401);
                    body.put("message", "Unauthorized: " + authException.getMessage());
                    body.put("data", null);
                    response.getWriter().write(objectMapper.writeValueAsString(body));
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setContentType("application/json");
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    Map<String, Object> body = new HashMap<>();
                    body.put("code", 403);
                    body.put("message", "Access denied: insufficient permissions");
                    body.put("data", null);
                    response.getWriter().write(objectMapper.writeValueAsString(body));
                })
            )
            // 用户 Token 过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // 管理员 Token 过滤器
            .addFilterBefore(jwtAdminAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允许所有本地开发端口
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
