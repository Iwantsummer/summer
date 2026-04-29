# 用户认证模块 - 测试用例

## 1. 模块概述

### 1.1 测试范围

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户注册 | POST | /api/auth/register | 普通用户注册 |
| 用户登录 | POST | /api/auth/login | 普通用户登录 |
| Google OAuth | POST | /api/auth/google | Google 第三方登录 |
| 获取当前用户 | GET | /api/auth/me | 获取登录用户信息 |
| 用户登出 | POST | /api/auth/logout | 用户登出 |
| 管理员登录 | POST | /api/admin/auth/login | 管理员登录 |
| 获取当前管理员 | GET | /api/admin/auth/me | 获取管理员信息 |
| 管理员登出 | POST | /api/admin/auth/logout | 管理员登出 |

### 1.2 测试环境

| 项目 | 说明 |
|------|------|
| 后端地址 | http://localhost:8080 |
| 前端地址 | http://localhost:5173 |
| 数据库 | MySQL vapeshop |
| 测试工具 | curl |

---

## 2. 用户注册测试用例

### 2.1 正常注册

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-001 |
| **用例名称** | 正常注册 - 填写所有必填字段 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"name": "张三", "email": "zhangsan@example.com", "password": "pass123"}` |
| **预期结果** | HTTP 200，返回 token 和用户信息 |
| **验证点** | 1. response.token 存在且不为空<br>2. response.user.id > 0<br>3. response.user.email = "zhangsan@example.com"<br>4. response.user.name = "张三" |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"张三","email":"zhangsan@example.com","password":"pass123"}'
```

**响应示例**:
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "user": {
    "id": 5,
    "email": "zhangsan@example.com",
    "name": "张三"
  }
}
```

---

### 2.2 注册 - 重复邮箱

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-002 |
| **用例名称** | 注册失败 - 邮箱已被注册 |
| **接口** | POST /api/auth/register |
| **前置条件** | 邮箱 "zhangsan@example.com" 已存在 |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"name": "李四", "email": "zhangsan@example.com", "password": "pass123"}` |
| **预期结果** | HTTP 400，返回错误信息 |
| **验证点** | 1. HTTP 状态码 = 400<br>2. response.message 包含 "Email already exists" 或类似错误 |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"李四","email":"zhangsan@example.com","password":"pass123"}'
```

---

### 2.3 注册 - 缺少必填字段 name

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-003 |
| **用例名称** | 注册失败 - 缺少 name 字段 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"email": "test@example.com", "password": "pass123"}` |
| **预期结果** | HTTP 400，返回参数错误 |
| **验证点** | 1. HTTP 状态码 = 400<br>2. response.message 包含参数错误信息 |

---

### 2.4 注册 - 缺少必填字段 email

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-004 |
| **用例名称** | 注册失败 - 缺少 email 字段 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"name": "测试用户", "password": "pass123"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 2.5 注册 - 缺少必填字段 password

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-005 |
| **用例名称** | 注册失败 - 缺少 password 字段 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"name": "测试用户", "email": "test@example.com"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 2.6 注册 - password 过短

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-006 |
| **用例名称** | 注册失败 - password 长度不足 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"name": "测试用户", "email": "test@example.com", "password": "123"}` |
| **预期结果** | HTTP 400，返回参数错误（如果后端有密码最小长度校验） |

---

### 2.7 注册 - email 格式错误

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-007 |
| **用例名称** | 注册失败 - email 格式非法 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"name": "测试用户", "email": "not-an-email", "password": "pass123"}` |
| **预期结果** | HTTP 400，返回参数错误（如果后端有 email 格式校验） |

---

### 2.8 注册 - 空请求体

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-REG-008 |
| **用例名称** | 注册失败 - 请求体为空 |
| **接口** | POST /api/auth/register |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

## 3. 用户登录测试用例

### 3.1 正常登录

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-001 |
| **用例名称** | 正常登录 - 正确邮箱和密码 |
| **接口** | POST /api/auth/login |
| **前置条件** | 用户已注册（email: zhangsan@example.com, password: pass123） |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"email": "zhangsan@example.com", "password": "pass123"}` |
| **预期结果** | HTTP 200，返回 token 和用户信息 |
| **验证点** | 1. response.token 存在且不为空<br>2. response.user.id > 0<br>3. response.user.email = "zhangsan@example.com" |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"zhangsan@example.com","password":"pass123"}'
```

**响应示例**:
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "user": {
    "id": 5,
    "email": "zhangsan@example.com",
    "name": "张三"
  }
}
```

---

### 3.2 登录 - 错误密码

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-002 |
| **用例名称** | 登录失败 - 密码错误 |
| **接口** | POST /api/auth/login |
| **前置条件** | 用户已注册（email: zhangsan@example.com, password: pass123） |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"email": "zhangsan@example.com", "password": "wrongpassword"}` |
| **预期结果** | HTTP 400，返回错误信息 |
| **验证点** | 1. HTTP 状态码 = 400<br>2. response.message 包含 "Invalid" 或 "密码错误" |

---

### 3.3 登录 - 用户不存在

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-003 |
| **用例名称** | 登录失败 - 用户不存在 |
| **接口** | POST /api/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"email": "nonexist@example.com", "password": "pass123"}` |
| **预期结果** | HTTP 400，返回错误信息 |
| **验证点** | 1. HTTP 状态码 = 400<br>2. response.message 包含 "Invalid" 或 "不存在" |

---

### 3.4 登录 - 缺少 email 字段

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-004 |
| **用例名称** | 登录失败 - 缺少 email |
| **接口** | POST /api/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"password": "pass123"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 3.5 登录 - 缺少 password 字段

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-005 |
| **用例名称** | 登录失败 - 缺少 password |
| **接口** | POST /api/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"email": "zhangsan@example.com"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 3.6 登录 - 空请求体

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-006 |
| **用例名称** | 登录失败 - 请求体为空 |
| **接口** | POST /api/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

## 4. Google OAuth 测试用例

### 4.1 Google 登录 - 新用户（自动注册）

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-001 |
| **用例名称** | Google 登录 - 新用户自动注册并登录 |
| **接口** | POST /api/auth/google |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"googleId": "google_123456", "email": "newuser@gmail.com", "name": "New User"}` |
| **预期结果** | HTTP 200，创建新用户并返回 token |
| **验证点** | 1. response.token 存在<br>2. response.user.email = "newuser@gmail.com"<br>3. 数据库新增一条 users 记录 |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/google \
  -H "Content-Type: application/json" \
  -d '{"googleId":"google_123456","email":"newuser@gmail.com","name":"New User"}'
```

---

### 4.2 Google 登录 - 已绑定用户（直接登录）

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-002 |
| **用例名称** | Google 登录 - 已存在的 Google ID 直接登录 |
| **接口** | POST /api/auth/google |
| **前置条件** | 存在 googleId = "google_123456" 的用户 |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"googleId": "google_123456", "email": "existing@gmail.com", "name": "Existing User"}` |
| **预期结果** | HTTP 200，直接返回 token，不创建新用户 |
| **验证点** | 1. response.token 存在<br>2. 数据库没有新增记录 |

---

### 4.3 Google 登录 - 缺少 googleId

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-003 |
| **用例名称** | Google 登录失败 - 缺少 googleId |
| **接口** | POST /api/auth/google |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"email": "user@gmail.com", "name": "User"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 4.4 Google 登录 - 缺少 email

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-004 |
| **用例名称** | Google 登录失败 - 缺少 email |
| **接口** | POST /api/auth/google |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"googleId": "google_123456", "name": "User"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 4.5 Google 登录 - 无效的 Google Token

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-005 |
| **用例名称** | Google 登录失败 - 无效的 Token |
| **接口** | POST /api/auth/google |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"googleId": "invalid_google_id", "email": "user@gmail.com", "name": "User"}` |
| **预期结果** | HTTP 400，返回错误（在后端验证 Google Token 时） |

---

## 5. 获取当前用户测试用例

### 5.1 正常获取

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ME-001 |
| **用例名称** | 获取当前用户 - 带有效 Token |
| **接口** | GET /api/auth/me |
| **前置条件** | 有效的用户 Token |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP 200，返回当前用户信息 |
| **验证点** | 1. response.id > 0<br>2. response.email 存在<br>3. response.name 存在 |

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..."
```

**响应示例**:
```json
{
  "id": 5,
  "email": "zhangsan@example.com",
  "name": "张三"
}
```

---

### 5.2 无 Token

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ME-002 |
| **用例名称** | 获取当前用户失败 - 无 Token |
| **接口** | GET /api/auth/me |
| **请求头** | 无 Authorization header |
| **预期结果** | HTTP 401 或 403，返回未授权错误 |
| **验证点** | 1. HTTP 状态码 = 401 或 403 |

---

### 5.3 Token 过期

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ME-003 |
| **用例名称** | 获取当前用户失败 - Token 过期 |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer {expired_token} |
| **预期结果** | HTTP 401 或 403，返回未授权错误 |

---

### 5.4 Token 格式错误

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ME-004 |
| **用例名称** | 获取当前用户失败 - Token 格式错误 |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer invalid_token_format |
| **预期结果** | HTTP 401 或 403，返回未授权错误 |

---

### 5.5 Token 被篡改

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ME-005 |
| **用例名称** | 获取当前用户失败 - Token 被篡改 |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer eyJhbGciOiJIUzM4NCJ9...（伪造） |
| **预期结果** | HTTP 401 或 403，返回未授权错误 |

---

## 6. 用户登出测试用例

### 6.1 正常登出

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGOUT-001 |
| **用例名称** | 正常登出 - 带有效 Token |
| **接口** | POST /api/auth/logout |
| **前置条件** | 有效的用户 Token |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP 200 |
| **说明** | JWT 无状态，logout 由前端删除 token |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..."
```

---

### 6.2 登出 - 无 Token

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGOUT-002 |
| **用例名称** | 登出失败 - 无 Token |
| **接口** | POST /api/auth/logout |
| **请求头** | 无 Authorization header |
| **预期结果** | HTTP 401 或 403 |

---

## 7. 管理员登录测试用例

### 7.1 正常登录

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGIN-001 |
| **用例名称** | 正常登录 - 正确用户名和密码 |
| **接口** | POST /api/admin/auth/login |
| **前置条件** | 管理员账号存在（username: admin, password: admin123） |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"username": "admin", "password": "admin123"}` |
| **预期结果** | HTTP 200，返回 token 和管理员信息 |
| **验证点** | 1. response.token 存在<br>2. response.admin.id > 0<br>3. response.admin.username = "admin" |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**响应示例**:
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "admin": {
    "id": 1,
    "username": "admin",
    "name": "Administrator",
    "email": "admin@vapeshop.com"
  }
}
```

---

### 7.2 管理员登录 - 错误密码

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGIN-002 |
| **用例名称** | 登录失败 - 密码错误 |
| **接口** | POST /api/admin/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"username": "admin", "password": "wrongpassword"}` |
| **预期结果** | HTTP 400，返回错误信息 |

---

### 7.3 管理员登录 - 用户不存在

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGIN-003 |
| **用例名称** | 登录失败 - 用户不存在 |
| **接口** | POST /api/admin/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"username": "nonexist", "password": "admin123"}` |
| **预期结果** | HTTP 400，返回错误信息 |

---

### 7.4 管理员登录 - 缺少 username

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGIN-004 |
| **用例名称** | 登录失败 - 缺少 username |
| **接口** | POST /api/admin/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"password": "admin123"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

### 7.5 管理员登录 - 缺少 password

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGIN-005 |
| **用例名称** | 登录失败 - 缺少 password |
| **接口** | POST /api/admin/auth/login |
| **请求头** | Content-Type: application/json |
| **请求参数** | `{"username": "admin"}` |
| **预期结果** | HTTP 400，返回参数错误 |

---

## 8. 获取当前管理员测试用例

### 8.1 正常获取

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-ME-001 |
| **用例名称** | 获取当前管理员 - 带有效 Token |
| **接口** | GET /api/admin/auth/me |
| **前置条件** | 有效的管理员 Token |
| **请求头** | Authorization: Bearer {admin_token} |
| **预期结果** | HTTP 200，返回当前管理员信息 |
| **验证点** | 1. response.id > 0<br>2. response.username 存在<br>3. response.name 存在 |

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/admin/auth/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..."
```

**响应示例**:
```json
{
  "id": 1,
  "username": "admin",
  "name": "Administrator",
  "email": "admin@vapeshop.com"
}
```

---

### 8.2 无 Token

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-ME-002 |
| **用例名称** | 获取当前管理员失败 - 无 Token |
| **接口** | GET /api/admin/auth/me |
| **请求头** | 无 Authorization header |
| **预期结果** | HTTP 401 或 403 |

---

### 8.3 使用用户 Token 访问管理员接口

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-ME-003 |
| **用例名称** | 获取当前管理员失败 - 权限不足 |
| **接口** | GET /api/admin/auth/me |
| **请求头** | Authorization: Bearer {user_token}（普通用户 token） |
| **预期结果** | HTTP 403 |
| **验证点** | 普通用户不能访问管理员接口 |

---

## 9. 管理员登出测试用例

### 9.1 正常登出

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGOUT-001 |
| **用例名称** | 正常登出 - 带有效 Token |
| **接口** | POST /api/admin/auth/logout |
| **前置条件** | 有效的管理员 Token |
| **请求头** | Authorization: Bearer {admin_token} |
| **预期结果** | HTTP 200 |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/admin/auth/logout \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..."
```

---

### 9.2 登出 - 无 Token

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-ADMIN-LOGOUT-002 |
| **用例名称** | 登出失败 - 无 Token |
| **接口** | POST /api/admin/auth/logout |
| **请求头** | 无 Authorization header |
| **预期结果** | HTTP 401 或 403 |

---

## 10. 安全测试用例

### 10.1 SQL 注入 - 注册

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-001 |
| **用例名称** | 安全测试 - SQL 注入防护（注册） |
| **接口** | POST /api/auth/register |
| **请求参数** | `{"name": "admin", "email": "' OR '1'='1", "password": "pass123"}` |
| **预期结果** | HTTP 400，不执行注入 |

---

### 10.2 SQL 注入 - 登录

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-002 |
| **用例名称** | 安全测试 - SQL 注入防护（登录） |
| **接口** | POST /api/auth/login |
| **请求参数** | `{"email": "' OR '1'='1", "password": "' OR '1'='1"}` |
| **预期结果** | HTTP 400，不执行注入 |

---

### 10.3 XSS 攻击 - 注册

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-003 |
| **用例名称** | 安全测试 - XSS 防护 |
| **接口** | POST /api/auth/register |
| **请求参数** | `{"name": "<script>alert('xss')</script>", "email": "xss@example.com", "password": "pass123"}` |
| **预期结果** | HTTP 200，但 name 字段被转义存储或拒绝 |

---

### 10.4 密码强度测试

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-004 |
| **用例名称** | 安全测试 - 弱密码检测 |
| **接口** | POST /api/auth/register |
| **请求参数** | `{"name": "测试", "email": "test@example.com", "password": "123456"}` |
| **预期结果** | 建议拒绝（如果后端有弱密码检测）或 HTTP 200 |

---

## 11. 测试用例汇总

| 用例编号 | 模块 | 用例名称 | 优先级 |
|----------|------|----------|--------|
| AUTH-REG-001 | 注册 | 正常注册 | P0 |
| AUTH-REG-002 | 注册 | 重复邮箱 | P0 |
| AUTH-REG-003 | 注册 | 缺少 name | P1 |
| AUTH-REG-004 | 注册 | 缺少 email | P1 |
| AUTH-REG-005 | 注册 | 缺少 password | P1 |
| AUTH-LOGIN-001 | 登录 | 正常登录 | P0 |
| AUTH-LOGIN-002 | 登录 | 错误密码 | P0 |
| AUTH-LOGIN-003 | 登录 | 用户不存在 | P0 |
| AUTH-GOOGLE-001 | Google | 新用户登录 | P1 |
| AUTH-GOOGLE-002 | Google | 已绑定用户登录 | P1 |
| AUTH-ME-001 | 获取用户 | 正常获取 | P0 |
| AUTH-ME-002 | 获取用户 | 无 Token | P0 |
| AUTH-LOGOUT-001 | 登出 | 正常登出 | P0 |
| AUTH-ADMIN-LOGIN-001 | 管理员登录 | 正常登录 | P0 |
| AUTH-ADMIN-LOGIN-002 | 管理员登录 | 错误密码 | P0 |
| AUTH-ADMIN-ME-001 | 获取管理员 | 正常获取 | P0 |
| AUTH-ADMIN-ME-003 | 获取管理员 | 权限不足 | P0 |
| AUTH-SEC-001 | 安全 | SQL 注入 | P1 |
| AUTH-SEC-002 | 安全 | SQL 注入 | P1 |

---

## 12. 测试数据准备

### 12.1 用户测试数据

| 用途 | email | password | name |
|------|-------|----------|------|
| 正常注册 | testuser@example.com | pass123 | 测试用户 |
| 重复邮箱测试 | existing@example.com | pass123 | 已存在用户 |
| 登录测试 | zhangsan@example.com | pass123 | 张三 |

### 12.2 管理员测试数据

| 用途 | username | password | name |
|------|----------|----------|------|
| 正常登录 | admin | admin123 | Administrator |
| 错误密码测试 | admin | wrongpass | - |
| 不存在用户测试 | nonexist | admin123 | - |

### 12.3 Google OAuth 测试数据

| 用途 | googleId | email | name |
|------|----------|-------|------|
| 新用户 | google_new_001 | newuser@gmail.com | New User |
| 已存在用户 | google_existing_001 | existing@gmail.com | Existing User |
