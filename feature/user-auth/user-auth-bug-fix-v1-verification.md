# Bug Fix 验证日记 - 第二轮

## 验证日期
2026-04-01

---

## AUTH-BUG-001: 管理员登录返回 403

### 验证命令
```bash
curl -X POST http://localhost:8080/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 修复前
```
HTTP 403, Body: (空)
```

### 修复后
```
HTTP 400, Body: {"code":400,"data":null,"message":"Invalid username or password"}
```

### 结论
✅ **已修复** - 不再返回无响应体的 403，而是返回包含明确错误信息的 400 响应。

---

## AUTH-BUG-002: RegisterRequest 缺少参数校验

### 验证命令
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'
```

### 修复前
```
HTTP 200, name 被设置为 null
```

### 修复后
```
HTTP 400, Body: {"code":400,"message":"Validation failed","errors":{"name":"Name is required"},"data":null}
```

### 结论
✅ **已修复** - 参数校验正常工作，缺少 name 字段时返回 400 错误。

---

## AUTH-BUG-003: 错误响应无 response body

### 验证命令
```bash
# 测试登录失败
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"wrong"}'

# 测试无 token 访问
curl -X GET http://localhost:8080/api/auth/me
```

### 修复前
```
登录失败: HTTP 403, Body: (空)
无 token 访问: HTTP 403, Body: (空)
```

### 修复后
```
登录失败: HTTP 400, Body: {"code":400,"data":null,"message":"Invalid email or password"}
无 token 访问: HTTP 403 (符合安全预期)
```

### 结论
✅ **已修复** - 业务错误现在都返回包含错误信息的 JSON 响应体。

---

## 验证文件清单

| 文件 | 验证结果 |
|------|----------|
| SecurityConfig.java | ✅ `/api/admin/auth/login` 已放在 `/api/admin/**` 之前 |
| RegisterRequest.java | ✅ 所有字段都有 @NotBlank 注解 |
| AuthController.java | ✅ @Valid 注解已添加 |
| GlobalExceptionHandler.java | ✅ 新增文件，处理所有异常 |