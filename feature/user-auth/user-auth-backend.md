# 用户认证模块 - 后端开发笔记

## 概述
用户注册/登录、管理员登录，JWT Token 认证

## 引用依赖

```xml
<!-- pom.xml -->
<dependencies>
    <!-- Spring Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.11.5</version>
    </dependency>

    <!-- Google OAuth -->
    <dependency>
        <groupId>com.google.http-client</groupId>
        <artifactId>google-http-client</artifactId>
    </dependency>

    <!-- MySQL + JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
</dependencies>
```

## 数据表

### users 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| email | VARCHAR(255) | 邮箱（唯一） |
| password_hash | VARCHAR(255) | 密码哈希 |
| name | VARCHAR(100) | 姓名 |
| google_id | VARCHAR(255) | Google ID（唯一） |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### admin_users 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(100) | 用户名（唯一） |
| password_hash | VARCHAR(255) | 密码哈希 |
| name | VARCHAR(100) | 姓名 |
| email | VARCHAR(255) | 邮箱（唯一） |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## API 接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | 公开 |
| POST | /api/auth/login | 用户登录 | 公开 |
| POST | /api/auth/google | Google OAuth | 公开 |
| GET | /api/auth/me | 获取当前用户 | 用户 |
| POST | /api/auth/logout | 登出 | 用户 |
| POST | /api/admin/auth/login | 管理员登录 | 公开 |
| GET | /api/admin/auth/me | 获取当前管理员 | 管理员 |
| POST | /api/admin/auth/logout | 管理员登出 | 管理员 |

## 对接第三方：Google OAuth

### 流程图
```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│  用户   │────▶│ 前端   │────▶│ 后端   │────▶│ Google │
│        │     │        │     │        │     │  服务器 │
└─────────┘     └─────────┘     └─────────┘     └─────────┘
                                    │                │
                                    │  1. 发起授权   │
                                    │────────────────▶│
                                    │                │
                                    │  2. 返回 code  │
                                    │◀────────────────│
                                    │                │
                                    │  3. 兑换 token │
                                    │────────────────▶│
                                    │                │
                                    │  4. 返回 id_token │
                                    │◀────────────────│
                                    │                │
                                    │  5. 验证并登录 │
                                    │────────────────▶│
```

### 实现步骤
```java
// 1. 配置 Google OAuth
@Configuration
public class GoogleOAuthConfig {
    @Value("${google.client-id}")
    private String clientId;

    @Value("${google.client-secret}")
    private String clientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;
}

// 2. 授权链接生成
public String getGoogleAuthUrl() {
    return "https://accounts.google.com/o/oauth2/v2/auth?" +
           "client_id=" + clientId +
           "&redirect_uri=" + redirectUri +
           "&response_type=code" +
           "&scope=email%20profile";
}

// 3. 兑换 token
public String exchangeCodeForToken(String code) {
    // POST https://oauth2.googleapis.com/token
    // params: code, client_id, client_secret, redirect_uri, grant_type
}

// 4. 获取用户信息
public GoogleUserInfo getUserInfo(String accessToken) {
    // GET https://www.googleapis.com/oauth2/v2/userinfo
    // Header: Authorization: Bearer {accessToken}
}
```

## 关键业务：JWT 认证流程

```
┌─────────┐     ┌─────────┐     ┌─────────┐
│  用户   │────▶│ 后端    │────▶│ JWT     │
│  登录   │     │ 验证    │     │ 生成    │
└─────────┘     └─────────┘     └─────────┘
                                  │
                                  ▼
                            ┌─────────┐
                            │ 返回    │
                            │ Token   │
                            └─────────┘
                                  │
                                  ▼
┌─────────┐     ┌─────────┐     ┌─────────┐
│ 前端    │◀────│ 存储    │◀────│ 后续    │
│ 请求    │     │ Token   │     │ 请求    │
└─────────┘     └─────────┘     └─────────┘
```

## 密码加密
```java
// BCrypt 加密
PasswordEncoder encoder = new BCryptPasswordEncoder();
String hash = encoder.encode(rawPassword);

// 验证
encoder.matches(rawPassword, hash);
```

## 状态
- [ ] 待开发
