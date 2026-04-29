package com.vapeshop.controller.admin;

import com.vapeshop.dto.AuthResponse;
import com.vapeshop.entity.Admin;
import com.vapeshop.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AdminService adminService;

    public AdminAuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        return ResponseEntity.ok(adminService.login(username, password));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse.AdminDto> getCurrentAdmin(@AuthenticationPrincipal Admin admin) {
        return ResponseEntity.ok(adminService.getCurrentAdmin(admin));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        adminService.logout();
        return ResponseEntity.ok().build();
    }
}
