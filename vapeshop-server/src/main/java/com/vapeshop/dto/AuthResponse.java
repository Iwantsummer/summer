package com.vapeshop.dto;

/**
 * 认证响应 DTO
 */
public class AuthResponse {
    private String token;
    private UserDto user;
    private AdminDto admin;

    public AuthResponse() {}

    public AuthResponse(String token, UserDto user) {
        this.token = token;
        this.user = user;
    }

    public AuthResponse(String token, AdminDto admin) {
        this.token = token;
        this.admin = admin;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }
    public AdminDto getAdmin() { return admin; }
    public void setAdmin(AdminDto admin) { this.admin = admin; }

    /**
     * 创建用户认证响应
     */
    public static AuthResponse ofUser(String token, UserDto user) {
        return new AuthResponse(token, user);
    }

    /**
     * 创建管理员认证响应
     */
    public static AuthResponse ofAdmin(String token, AdminDto admin) {
        return new AuthResponse(token, admin);
    }

    /**
     * 用户信息 DTO
     */
    public static class UserDto {
        private Long id;
        private String email;
        private String name;

        public UserDto() {}

        public UserDto(Long id, String email, String name) {
            this.id = id;
            this.email = email;
            this.name = name;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    /**
     * 管理员信息 DTO
     */
    public static class AdminDto {
        private Long id;
        private String username;
        private String name;
        private String email;

        public AdminDto() {}

        public AdminDto(Long id, String username, String name, String email) {
            this.id = id;
            this.username = username;
            this.name = name;
            this.email = email;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}
