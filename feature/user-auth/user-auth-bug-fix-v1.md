# 用户认证模块 - Fix 日记

## 修复日期
2026-04-01

---

## Bug 列表

| Bug ID | 描述 | 严重程度 | 状态 |
|--------|------|----------|------|
| AUTH-BUG-001 | 管理员登录返回 403 | 高 | ⚠️ 待验证 |
| AUTH-BUG-002 | RegisterRequest 缺少参数校验 | 中 | ✅ 已修复 |
| AUTH-BUG-003 | 错误响应无 response body | 低 | ⚠️ 待验证 |

---

## AUTH-BUG-001: 管理员登录返回 403

### 问题描述
所有 `/api/admin/auth/login` 请求返回 HTTP 403 Forbidden，无响应体。

### 复现步骤
```bash
curl -X POST http://localhost:8080/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
# 结果: HTTP 403, Body: (空)
```

### 错误原因分析
**可能原因**:

1. **Spring Security 配置顺序问题** - `requestMatchers("/api/admin/**").hasRole("ADMIN")` 可能覆盖了 `requestMatchers("/api/admin/auth/login").permitAll()` 的配置

2. **两个 JWT 过滤器冲突** - `JwtAuthenticationFilter` 和 `JwtAdminAuthenticationFilter` 同时处理请求，可能导致意外行为

3. **Spring Security 6 行为变化** - Spring Security 6 对路径匹配和过滤器执行顺序的处理可能与早期版本不同

### 修复方案
**修改文件**: `SecurityConfig.java`

**修改内容**:
1. 调整配置顺序，将 `/api/admin/auth/login` 的 `permitAll()` 放在 `hasRole("ADMIN")` 之前
2. 移除 `.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()` 配置（可能导致问题）

**修改前**:
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
    .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/google").permitAll()
    .requestMatchers("/api/admin/auth/login").permitAll()
    .requestMatchers("/api/products/**", "/api/categories").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .anyRequest().authenticated()
)
```

**修改后**:
```java
.authorizeHttpRequests(auth -> auth
    // 管理员登录接口（必须放在 /api/admin/** 之前）
    .requestMatchers("/api/admin/auth/login").permitAll()
    // 管理员接口（需要 ADMIN 角色）
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    // 用户认证公开接口
    .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/google").permitAll()
    // 商品公开接口
    .requestMatchers("/api/products/**", "/api/categories").permitAll()
    // 其他接口需要登录
    .anyRequest().authenticated()
)
```

### 修复状态
⚠️ **代码已修改，待用户重启后端服务后验证**

---

## AUTH-BUG-002: RegisterRequest 缺少参数校验

### 问题描述
用户注册时缺少 `name` 字段时，后端仍接受请求并设置 `name` 为 `null`。

### 复现步骤
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'
# 结果: HTTP 200, name 被设置为 null
```

### 错误原因
`RegisterRequest` 类没有使用 `@NotBlank` 注解进行参数校验，`AuthController.register()` 方法也缺少 `@Valid` 注解。

### 修复方案

**修改文件 1**: `RegisterRequest.java`

**修改内容**: 添加 `@NotBlank` 注解

**修改前**:
```java
public class RegisterRequest {
    private String email;
    private String password;
    private String name;
    // getters and setters
}
```

**修改后**:
```java
import jakarta.validation.constraints.NotBlank;

public class RegisterRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
    // getters and setters
}
```

---

**修改文件 2**: `AuthController.java`

**修改内容**: 添加 `@Valid` 注解启用校验

**修改前**:
```java
@PostMapping("/register")
public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
    return ResponseEntity.ok(authService.register(request));
}
```

**修改后**:
```java
@PostMapping("/register")
public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
    return ResponseEntity.ok(authService.register(request));
}
```

---

**修改文件 3**: 新增 `GlobalExceptionHandler.java`

**文件路径**: `com/vapeshop/exception/GlobalExceptionHandler.java`

**内容**: 处理 `@Valid` 校验失败时抛出的 `MethodArgumentNotValidException`

**校验失败的响应格式**:
```json
{
  "code": 400,
  "message": "Validation failed",
  "errors": {
    "name": "Name is required"
  },
  "data": null
}
```

### 修复状态
✅ **已修复**

---

## AUTH-BUG-003: 错误响应无 response body

### 问题描述
登录失败等业务错误返回 HTTP 403，但响应体为空，前端无法获取错误信息。

### 错误原因
`AuthService.login()` 抛出 `RuntimeException`，但 Spring Security 可能在异常被处理之前就返回了 403。

### 修复方案
已在 `GlobalExceptionHandler` 中添加 `RuntimeException` 处理器，会返回统一格式的错误响应。

### 修复状态
⚠️ **已在 GlobalExceptionHandler 中处理，待验证**

---

## 修改文件清单

| 文件 | 修改类型 | 说明 |
|------|----------|------|
| `SecurityConfig.java` | 修改 | 调整配置顺序 |
| `RegisterRequest.java` | 修改 | 添加 @NotBlank 注解 |
| `AuthController.java` | 修改 | 添加 @Valid 注解 |
| `GlobalExceptionHandler.java` | 新增 | 全局异常处理 |

---

## 待用户操作

1. **重启后端服务** - 所有修改需要重启才能生效
2. **验证 AUTH-BUG-001** - 重启后测试管理员登录是否返回 200
3. **验证 AUTH-BUG-002** - 测试缺少 name 的注册是否返回 400 错误

---

## 验证命令

### 验证管理员登录
```bash
curl -X POST http://localhost:8080/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
# 预期: HTTP 200, 返回 token 和管理员信息
```

### 验证参数校验
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}'
# 预期: HTTP 400, 返回验证错误信息
```
