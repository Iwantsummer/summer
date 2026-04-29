package com.vapeshop.service;

import com.vapeshop.dto.AuthResponse;
import com.vapeshop.entity.Admin;
import com.vapeshop.exception.BusinessException;
import com.vapeshop.repository.AdminRepository;
import com.vapeshop.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public AuthResponse login(String username, String password) {
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Invalid username or password"));

        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new BusinessException("Invalid username or password");
        }

        String token = tokenProvider.generateAdminToken(admin.getId(), admin.getUsername(), admin.getPasswordChangedAt());
        return AuthResponse.ofAdmin(token, toAdminDto(admin));
    }

    public AuthResponse.AdminDto getCurrentAdmin(Admin admin) {
        return toAdminDto(admin);
    }

    public void logout() {
        // JWT 无状态，logout 由前端删除 token
    }

    private AuthResponse.AdminDto toAdminDto(Admin admin) {
        AuthResponse.AdminDto dto = new AuthResponse.AdminDto();
        dto.setId(admin.getId());
        dto.setUsername(admin.getUsername());
        dto.setName(admin.getName());
        dto.setEmail(admin.getEmail());
        return dto;
    }
}
