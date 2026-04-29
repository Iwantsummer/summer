package com.vapeshop.service;

import com.vapeshop.dto.AuthResponse;
import com.vapeshop.dto.LoginRequest;
import com.vapeshop.dto.RegisterRequest;
import com.vapeshop.entity.User;
import com.vapeshop.exception.BusinessException;
import com.vapeshop.repository.UserRepository;
import com.vapeshop.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

@Service
public class AuthService {

    // Email 格式校验正则（与 @Email 注解保持一致）
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final GoogleTokenVerifier googleTokenVerifier;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider,
                       GoogleTokenVerifier googleTokenVerifier) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.googleTokenVerifier = googleTokenVerifier;
    }

    public AuthResponse login(LoginRequest request) {
        // 手动校验 email 格式，确保返回精确的校验错误信息
        String email = request.getEmail();
        if (!isValidEmail(email)) {
            throw new BusinessException("Invalid email format");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("Invalid email or password");
        }

        String token = tokenProvider.generateUserToken(user.getId(), user.getEmail(), user.getPasswordChangedAt());
        return AuthResponse.ofUser(token, toUserDto(user));
    }

    public AuthResponse register(RegisterRequest request) {
        // 校验 email 格式
        String email = request.getEmail();
        if (!isValidEmail(email)) {
            throw new BusinessException("Invalid email format");
        }

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());

        user = userRepository.save(user);

        String token = tokenProvider.generateUserToken(user.getId(), user.getEmail(), user.getPasswordChangedAt());
        return AuthResponse.ofUser(token, toUserDto(user));
    }

    /**
     * Google OAuth 登录/注册
     *
     * @param idToken Google ID Token (JWT)，由前端 Google Sign-In 获取
     * @param name 可选的姓名，如果 token 中没有则使用
     * @return 认证响应
     */
    public AuthResponse googleAuth(String idToken, String name) {
        // 验证 Google Token，获取真实的用户信息
        GoogleTokenVerifier.GoogleTokenInfo tokenInfo = googleTokenVerifier.verify(idToken);

        // 查找或创建用户
        User user = userRepository.findByGoogleId(tokenInfo.getGoogleId()).orElse(null);

        if (user == null) {
            // 新用户，自动注册
            user = new User();
            user.setGoogleId(tokenInfo.getGoogleId());
            user.setEmail(tokenInfo.getEmail());
            // 优先使用 Google 返回的姓名，否则使用前端提供的姓名
            user.setName(name != null && !name.isBlank() ? name : "VapeShop User");
            user = userRepository.save(user);
        }

        String token = tokenProvider.generateUserToken(user.getId(), user.getEmail(), user.getPasswordChangedAt());
        return AuthResponse.ofUser(token, toUserDto(user));
    }

    public void logout() {
        // JWT 无状态，logout 由前端删除 token
        // 如需服务端登出功能，可使用 Token 黑名单或 Redis 存储
    }

    public AuthResponse.UserDto getCurrentUser(User user) {
        return toUserDto(user);
    }

    private boolean isValidEmail(String email) {
        return StringUtils.hasText(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    private AuthResponse.UserDto toUserDto(User user) {
        AuthResponse.UserDto dto = new AuthResponse.UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        return dto;
    }
}
