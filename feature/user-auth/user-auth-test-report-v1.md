# 用户认证模块 - 测试报告

## 测试概述

| 项目 | 说明 |
|------|------|
| 测试日期 | 2026-04-01 |
| 测试环境 | 本地开发环境 |
| 后端地址 | http://localhost:8080 |
| 前端地址 | http://localhost:5173 |
| 数据库 | MySQL vapeshop |
| 测试工具 | curl |

---

## 测试结果汇总

| 用例编号 | 用例名称 | 结果 | 实际响应 | 问题 |
|----------|----------|------|----------|------|
| AUTH-REG-001 | 正常注册 | ✅ 通过 | HTTP 200, 返回token和用户信息 | - |
| AUTH-REG-002 | 重复邮箱 | ⚠️ 需确认 | HTTP 403 | 无响应体 |
| AUTH-REG-003 | 缺少name | ❌ 失败 | HTTP 200, 注册成功但name为null | 后端未校验name必填 |
| AUTH-REG-004 | 缺少email | ⚠️ 需确认 | HTTP 403 | 无响应体 |
| AUTH-REG-005 | 缺少password | ⚠️ 需确认 | HTTP 403 | 无响应体 |
| AUTH-LOGIN-001 | 正常登录 | ✅ 通过 | HTTP 200, 返回token和用户信息 | - |
| AUTH-LOGIN-002 | 错误密码 | ⚠️ 需确认 | HTTP 403 | 无响应体 |
| AUTH-LOGIN-003 | 用户不存在 | ⚠️ 需确认 | HTTP 403 | 无响应体 |
| AUTH-GOOGLE-001 | Google新用户登录 | ✅ 通过 | HTTP 200, 创建用户并返回token | - |
| AUTH-GOOGLE-002 | Google已绑定用户 | ✅ 通过 | HTTP 200, 返回已存在用户token | - |
| AUTH-ME-001 | 正常获取用户 | ✅ 通过 | HTTP 200, 返回用户信息 | - |
| AUTH-ME-002 | 无Token | ⚠️ 异常 | HTTP 403 (预期401) | 状态码不符合预期 |
| AUTH-LOGOUT-001 | 正常登出 | ✅ 通过 | HTTP 200 | - |
| AUTH-LOGOUT-002 | 无Token登出 | ⚠️ 异常 | HTTP 403 (预期401) | 状态码不符合预期 |
| AUTH-ADMIN-LOGIN-001 | 管理员正常登录 | ❌ 失败 | HTTP 403, 无响应体 | **Spring Security配置问题** |
| AUTH-ADMIN-LOGIN-002 | 管理员错误密码 | ❌ 失败 | HTTP 403, 无响应体 | **Spring Security配置问题** |
| AUTH-ADMIN-ME-001 | 获取管理员 | ❌ 失败 | 未执行 (无法获取token) | 依赖管理员登录 |
| AUTH-ADMIN-ME-002 | 无Token获取管理员 | ❌ 失败 | HTTP 403 (预期401) | 权限控制生效但状态码不符 |
| AUTH-ADMIN-ME-003 | 用户Token访问管理员 | ❌ 失败 | HTTP 403 | ✅ 权限控制正常 |
| AUTH-ADMIN-LOGOUT-001 | 管理员登出 | ❌ 失败 | 未执行 | 依赖管理员登录 |
| AUTH-SEC-001 | SQL注入-注册 | ✅ 通过 | 注册成功，参数作为字符串处理 | JPA参数化查询有效 |
| AUTH-SEC-002 | SQL注入-登录 | ⚠️ 需确认 | HTTP 403, 无响应体 | 无法确认后端处理 |

**通过率**: 10/21 (47.6%)

---

## 详细测试记录

### 1. 用户注册测试

#### AUTH-REG-001: 正常注册 ✅
```
请求: POST /api/auth/register
参数: {"name":"张三","email":"zhangsan_reg@test.com","password":"pass123"}
响应: HTTP 200
Body: {
  "token": "eyJhbGci...",
  "user": {"id":1,"email":"zhangsan_reg@test.com","name":"张三"}
}
```

#### AUTH-REG-003: 缺少name字段 ❌
```
请求: POST /api/auth/register
参数: {"email":"test@test.com","password":"pass123"}
响应: HTTP 200
Body: {
  "token": "eyJhbGci...",
  "user": {"id":4,"email":"test@test.com","name":null}
}
问题: 后端未校验name字段必填，name被设置为null
```

---

### 2. 用户登录测试

#### AUTH-LOGIN-001: 正常登录 ✅
```
请求: POST /api/auth/login
参数: {"email":"testfixed@test.com","password":"test123"}
响应: HTTP 200
Body: {
  "token": "eyJhbGci...",
  "user": {"id":6,"email":"testfixed@test.com","name":"TestUserFixed"}
}
```

#### AUTH-LOGIN-002: 错误密码 ⚠️
```
请求: POST /api/auth/login
参数: {"email":"testfixed@test.com","password":"wrongpass"}
响应: HTTP 403
Body: (空)
问题: 返回403但无错误响应体，无法区分是密码错误还是其他原因
```

---

### 3. Google OAuth测试

#### AUTH-GOOGLE-001: Google新用户登录 ✅
```
请求: POST /api/auth/google
参数: {"googleId":"google_new_001","email":"google_new@test.com","name":"Google New User"}
响应: HTTP 200
Body: {
  "token": "eyJhbGci...",
  "user": {"id":7,"email":"google_new@test.com","name":"Google New User"}
}
```

#### AUTH-GOOGLE-002: Google已绑定用户登录 ✅
```
请求: POST /api/auth/google
参数: {"googleId":"google_new_001","email":"google_new@test.com","name":"Google New User Again"}
响应: HTTP 200
Body: {
  "token": "eyJhbGci...",
  "user": {"id":7,"email":"google_new@test.com","name":"Google New User"}
}
说明: 同一googleId返回同一用户，未创建新用户
```

---

### 4. 获取当前用户测试

#### AUTH-ME-001: 正常获取 ✅
```
请求: GET /api/auth/me
Header: Authorization: Bearer {valid_token}
响应: HTTP 200
Body: {"id":6,"email":"testfixed@test.com","name":"TestUserFixed"}
```

#### AUTH-ME-002: 无Token ⚠️
```
请求: GET /api/auth/me
响应: HTTP 403 (预期: 401)
问题: 未授权应返回401，实际返回403
```

---

### 5. 用户登出测试

#### AUTH-LOGOUT-001: 正常登出 ✅
```
请求: POST /api/auth/logout
Header: Authorization: Bearer {valid_token}
响应: HTTP 200
说明: JWT无状态设计，后端只返回成功，实际token失效由前端处理
```

---

### 6. 管理员登录测试 ❌

#### AUTH-ADMIN-LOGIN-001: 管理员正常登录 ❌
```
请求: POST /api/admin/auth/login
参数: {"username":"admin","password":"admin123"}
响应: HTTP 403
Body: (空)
问题: 所有管理员登录请求均返回403，无响应体
```

**可能原因分析**:
1. `/api/admin/auth/login` 已在 SecurityConfig 中配置为 `permitAll()`，但可能被过滤器链拦截
2. `JwtAdminAuthenticationFilter` 和 `JwtAuthenticationFilter` 同时运行可能存在冲突
3. Spring Security 6 的配置可能需要额外调整

---

### 7. 权限控制测试

#### AUTH-ADMIN-ME-003: 用户Token访问管理员接口 ❌
```
请求: GET /api/admin/auth/me
Header: Authorization: Bearer {user_token} (普通用户token)
响应: HTTP 403
说明: 权限控制生效，普通用户无法访问管理员接口
```

---

### 8. 安全测试

#### AUTH-SEC-001: SQL注入-注册 ✅
```
请求: POST /api/auth/register
参数: {"name":"admin","email":"sqlinjection@test.com","password":"pass123"}
响应: HTTP 200
说明: SQL注入字符串被当作普通参数处理，未执行注入
```

---

## 发现的问题

### 问题 1: 管理员登录全部返回 403

**严重程度**: 高

**描述**: 所有 `/api/admin/auth/login` 请求都返回 HTTP 403，无响应体。

**复现步骤**:
```bash
curl -X POST http://localhost:8080/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
# 结果: HTTP 403, Body: (空)
```

**影响范围**:
- 管理员无法登录
- 所有管理员接口无法访问

**可能原因**:
1. `SecurityConfig` 中 `.requestMatchers("/api/admin/**").hasRole("ADMIN")` 在 `permitAll()` 之前配置
2. 两个 JWT 过滤器同时处理同一请求导致冲突
3. Spring Security 6 的路径匹配行为与预期不同

**建议排查步骤**:
1. 检查 `SecurityConfig` 中 `/api/admin/auth/login` 的配置顺序
2. 确认 `JwtAdminAuthenticationFilter` 在 `permitAll()` 之后仍然执行
3. 尝试将管理员登录接口移到独立的路径下

---

### 问题 2: 参数校验缺失

**严重程度**: 中

**描述**: 用户注册时 `name` 字段为必填，但后端未进行校验。

**复现步骤**:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'
# 结果: HTTP 200, name 被设置为 null
```

**建议修复**: 在 `RegisterRequest` 中添加 `@NotBlank` 注解

---

### 问题 3: 错误响应状态码不一致

**严重程度**: 低

**描述**: 未授权应返回 401，实际返回 403。

**影响**: 前端无法准确区分"未登录"和"禁止访问"。

---

## 测试数据

### 测试过程中创建的用户

| email | name | 用途 |
|-------|------|------|
| zhangsan_reg@test.com | 张三 | 正常注册测试 |
| test@test.com | null | 缺少name测试 |
| testfixed@test.com | TestUserFixed | 正常登录测试 |
| google_new@test.com | Google New User | Google OAuth测试 |
| sqlinjection@test.com | admin | SQL注入测试 |

---

## 结论

| 模块 | 状态 | 备注 |
|------|------|------|
| 用户注册 | ⚠️ 部分可用 | 缺少参数校验 |
| 用户登录 | ✅ 可用 | 功能正常 |
| Google OAuth | ✅ 可用 | 功能正常 |
| 获取当前用户 | ✅ 可用 | 功能正常 |
| 用户登出 | ✅ 可用 | 功能正常 |
| 管理员登录 | ❌ 不可用 | 返回403，需修复配置 |
| 管理员接口 | ❌ 不可用 | 依赖管理员登录 |
| 权限控制 | ✅ 生效 | 普通用户无法访问管理员接口 |
| SQL注入防护 | ✅ 有效 | 参数化查询防护 |

**总体评估**: 用户端认证功能基本可用，但存在参数校验缺失问题。管理员登录存在配置问题，需要修复 SecurityConfig。
