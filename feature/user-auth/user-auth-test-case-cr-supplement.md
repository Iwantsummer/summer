# user-auth 模块 - Code Review 补充测试用例

## 测试范围

| 类别 | 问题来源 | 用例数 |
|------|----------|--------|
| 参数校验补充 | 中优先级 #2, #3 | 6 |
| 错误状态码规范 | 高优先级 #1 | 4 |
| 安全测试补充 | 审查建议 | 6 |
| 性能测试 | 中优先级 #5 | 2 |
| 边界测试 | 审查建议 | 5 |

---

## 1. 参数校验补充测试

### 1.1 Google 登录参数校验

#### AUTH-GOOGLE-VALIDATE-001: 缺少 googleId

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-VALIDATE-001 |
| **用例名称** | Google 登录失败 - 缺少 googleId |
| **接口** | POST /api/auth/google |
| **请求参数** | `{"email": "user@gmail.com", "name": "User"}` |
| **预期结果** | HTTP 400，返回参数错误 |
| **验证点** | response.message 包含 "googleId" 相关错误 |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/google \
  -H "Content-Type: application/json" \
  -d '{"email":"user@gmail.com","name":"User"}'
```

---

#### AUTH-GOOGLE-VALIDATE-002: 缺少 email

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-VALIDATE-002 |
| **用例名称** | Google 登录失败 - 缺少 email |
| **接口** | POST /api/auth/google |
| **请求参数** | `{"googleId": "google_123456", "name": "User"}` |
| **预期结果** | HTTP 400，返回参数错误 |
| **验证点** | response.message 包含 "email" 相关错误 |

---

#### AUTH-GOOGLE-VALIDATE-003: 缺少 name（应允许，name 可选）

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-GOOGLE-VALIDATE-003 |
| **用例名称** | Google 登录 - name 可选 |
| **接口** | POST /api/auth/google |
| **请求参数** | `{"googleId": "google_123456", "email": "user@gmail.com"}` |
| **预期结果** | HTTP 200，创建用户，name 可为空或默认值 |

---

### 1.2 登录参数校验

#### AUTH-LOGIN-VALIDATE-001: 缺少 email

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-VALIDATE-001 |
| **用例名称** | 登录失败 - 缺少 email |
| **接口** | POST /api/auth/login |
| **请求参数** | `{"password": "pass123"}` |
| **预期结果** | HTTP 400，返回参数校验错误 |
| **验证点** | response.errors.email 包含校验失败信息 |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"password":"pass123"}'
```

---

#### AUTH-LOGIN-VALIDATE-002: 缺少 password

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-VALIDATE-002 |
| **用例名称** | 登录失败 - 缺少 password |
| **接口** | POST /api/auth/login |
| **请求参数** | `{"email": "user@example.com"}` |
| **预期结果** | HTTP 400，返回参数校验错误 |

---

#### AUTH-LOGIN-VALIDATE-003: email 格式错误

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-LOGIN-VALIDATE-003 |
| **用例名称** | 登录失败 - email 格式非法 |
| **接口** | POST /api/auth/login |
| **请求参数** | `{"email": "not-an-email", "password": "pass123"}` |
| **预期结果** | HTTP 400，返回 email 格式错误 |
| **验证点** | response.errors.email 包含格式校验失败信息 |

---

## 2. 错误状态码规范测试

### 2.1 未授权 vs 禁止访问

#### AUTH-STATUS-001: 未登录访问受保护接口

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-STATUS-001 |
| **用例名称** | 获取当前用户 - 未登录 |
| **接口** | GET /api/auth/me |
| **请求头** | 无 Authorization |
| **预期结果** | HTTP **401** Unauthorized |
| **验证点** | response.code = 401, response.message 包含 "Unauthorized" 或 "未授权" |

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/auth/me
```

---

#### AUTH-STATUS-002: 普通用户访问管理员接口

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-STATUS-002 |
| **用例名称** | 权限不足 - 普通用户访问管理员接口 |
| **接口** | GET /api/admin/auth/me |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP **403** Forbidden |
| **验证点** | response.code = 403, response.message 包含 "Forbidden" 或 "拒绝访问" |

---

#### AUTH-STATUS-003: Token 过期

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-STATUS-003 |
| **用例名称** | Token 过期 - 访问受保护接口 |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer {expired_token} |
| **预期结果** | HTTP **401** Unauthorized |
| **验证点** | response.code = 401 |

---

#### AUTH-STATUS-004: 管理员 Token 访问用户接口

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-STATUS-004 |
| **用例名称** | 角色错误 - 管理员 Token 访问用户接口 |
| **接口** | POST /api/auth/logout |
| **请求头** | Authorization: Bearer {admin_token} |
| **预期结果** | HTTP **200** 或 **403**（取决于业务逻辑） |
| **验证点** | 应明确拒绝或允许，不应返回 200 后处理异常 |

---

## 3. 安全测试补充

### 3.1 Google Token 伪造测试

#### AUTH-SEC-GOOGLE-001: 伪造 Google ID

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-GOOGLE-001 |
| **用例名称** | 安全测试 - 伪造 Google ID |
| **接口** | POST /api/auth/google |
| **请求参数** | `{"googleId": "fake_google_id_123", "email": "attacker@evil.com", "name": "Attacker"}` |
| **预期结果** | **不应**直接成功创建用户，应验证 Google Token |
| **说明** | 当前实现只接受 googleId，可能被伪造 |

---

#### AUTH-SEC-GOOGLE-002: Google Token 格式验证

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-GOOGLE-002 |
| **用例名称** | 安全测试 - 无效 Google Token 格式 |
| **接口** | POST /api/auth/google |
| **请求参数** | `{"googleId": "", "email": "test@gmail.com", "name": "Test"}` |
| **预期结果** | HTTP 400，参数校验失败 |

---

### 3.2 密码强度测试

#### AUTH-SEC-PASSWORD-001: 空密码

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-PASSWORD-001 |
| **用例名称** | 安全测试 - 空密码 |
| **接口** | POST /api/auth/register |
| **请求参数** | `{"name": "Test", "email": "test@example.com", "password": ""}` |
| **预期结果** | HTTP 400，参数校验失败 |

---

#### AUTH-SEC-PASSWORD-002: 弱密码 - 纯数字

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-PASSWORD-002 |
| **用例名称** | 安全测试 - 弱密码（纯数字） |
| **接口** | POST /api/auth/register |
| **请求参数** | `{"name": "Test", "email": "test@example.com", "password": "123456"}` |
| **预期结果** | 取决于策略：拒绝（HTTP 400）或允许（HTTP 200） |
| **说明** | 如果后端有弱密码检测应拒绝 |

---

#### AUTH-SEC-PASSWORD-003: 弱密码 - 短密码

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-PASSWORD-003 |
| **用例名称** | 安全测试 - 弱密码（长度不足） |
| **接口** | POST /api/auth/register |
| **请求参数** | `{"name": "Test", "email": "test@example.com", "password": "12"}` |
| **预期结果** | HTTP 400，密码长度校验失败（如果后端有最小长度校验） |

---

### 3.3 管理员权限边界测试

#### AUTH-SEC-ADMIN-001: 用户 Token 访问管理员创建接口

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-ADMIN-001 |
| **用例名称** | 安全测试 - 普通用户尝试创建商品 |
| **接口** | POST /api/admin/products |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP 403 Forbidden |

---

#### AUTH-SEC-ADMIN-002: 无 Token 访问管理员接口

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-SEC-ADMIN-002 |
| **用例名称** | 安全测试 - 无 Token 访问管理员接口 |
| **接口** | GET /api/admin/products |
| **预期结果** | HTTP 401 Unauthorized |

---

## 4. 性能测试

### 4.1 JWT 过滤器性能

#### AUTH-PERF-001: 公开接口无 Token 请求

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-PERF-001 |
| **用例名称** | 性能测试 - 公开接口不应执行 JWT 验证 |
| **接口** | GET /api/products |
| **请求头** | 无 Token |
| **预期结果** | HTTP 200，响应时间 < 50ms |
| **验证点** | 对比有无 Token 的响应时间，确认过滤器跳过公开路径 |

---

#### AUTH-PERF-002: 公开接口带无效 Token

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-PERF-002 |
| **用例名称** | 性能测试 - 公开接口带无效 Token 不应验证 |
| **接口** | GET /api/products |
| **请求头** | Authorization: Bearer invalid_token |
| **预期结果** | HTTP 200（忽略无效 Token） |
| **验证点** | 响应时间应与无 Token 接近 |

---

## 5. 边界测试

### 5.1 Token 边界测试

#### AUTH-BOUNDARY-001: Token 格式正确但无效

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-BOUNDARY-001 |
| **用例名称** | 边界测试 - 格式正确但内容无效的 Token |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer eyJhbGciOiJIUzM4NCJ9.invalid.payload |
| **预期结果** | HTTP 401 Unauthorized |

---

#### AUTH-BOUNDARY-002: Token 签名错误

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-BOUNDARY-002 |
| **用例名称** | 边界测试 - Token 签名被篡改 |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer {valid_token_with_wrong_signature} |
| **预期结果** | HTTP 401 Unauthorized |

---

#### AUTH-BOUNDARY-003: Token 已删除用户

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-BOUNDARY-003 |
| **用例名称** | 边界测试 - 用户被删除后 Token 仍有效 |
| **接口** | GET /api/auth/me |
| **请求头** | Authorization: Bearer {deleted_user_token} |
| **预期结果** | HTTP 401（用户不存在） |
| **说明** | JWT 无状态，需考虑是否需要黑名单机制 |

---

### 5.2 并发测试

#### AUTH-BOUNDARY-004: 并发登录同一账号

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-BOUNDARY-004 |
| **用例名称** | 边界测试 - 并发登录同一账号 |
| **接口** | POST /api/auth/login |
| **操作** | 同一账号同时发起 10 次登录请求 |
| **预期结果** | 全部返回 200，各自获得有效 Token |
| **验证点** | 无死锁、无数据竞争、10 个 Token 都可用 |

---

#### AUTH-BOUNDARY-005: 并发注册同一邮箱

| 项目 | 内容 |
|------|------|
| **用例编号** | AUTH-BOUNDARY-005 |
| **用例名称** | 边界测试 - 并发注册同一邮箱 |
| **接口** | POST /api/auth/register |
| **操作** | 同一邮箱同时发起 5 次注册请求 |
| **预期结果** | 1 次成功（200），4 次失败（400 Email already exists） |
| **验证点** | 数据库唯一约束生效，只有一条记录 |

---

## 测试用例汇总表

| 用例编号 | 类别 | 用例名称 | 优先级 |
|----------|------|----------|--------|
| AUTH-GOOGLE-VALIDATE-001 | 参数校验 | 缺少 googleId | P1 |
| AUTH-GOOGLE-VALIDATE-002 | 参数校验 | 缺少 email | P1 |
| AUTH-GOOGLE-VALIDATE-003 | 参数校验 | name 可选 | P2 |
| AUTH-LOGIN-VALIDATE-001 | 参数校验 | 缺少 email | P1 |
| AUTH-LOGIN-VALIDATE-002 | 参数校验 | 缺少 password | P1 |
| AUTH-LOGIN-VALIDATE-003 | 参数校验 | email 格式错误 | P1 |
| AUTH-STATUS-001 | 状态码 | 未登录访问 | P0 |
| AUTH-STATUS-002 | 状态码 | 权限不足 | P0 |
| AUTH-STATUS-003 | 状态码 | Token 过期 | P0 |
| AUTH-STATUS-004 | 状态码 | 角色错误 | P1 |
| AUTH-SEC-GOOGLE-001 | 安全 | 伪造 Google ID | P0 |
| AUTH-SEC-GOOGLE-002 | 安全 | 无效 Token 格式 | P1 |
| AUTH-SEC-PASSWORD-001 | 安全 | 空密码 | P1 |
| AUTH-SEC-PASSWORD-002 | 安全 | 弱密码-纯数字 | P2 |
| AUTH-SEC-PASSWORD-003 | 安全 | 弱密码-长度不足 | P1 |
| AUTH-SEC-ADMIN-001 | 安全 | 用户访问管理员接口 | P0 |
| AUTH-SEC-ADMIN-002 | 安全 | 无 Token 访问管理员 | P0 |
| AUTH-PERF-001 | 性能 | 公开接口无 Token | P2 |
| AUTH-PERF-002 | 性能 | 公开接口无效 Token | P2 |
| AUTH-BOUNDARY-001 | 边界 | 格式正确但无效 Token | P1 |
| AUTH-BOUNDARY-002 | 边界 | Token 签名错误 | P1 |
| AUTH-BOUNDARY-003 | 边界 | Token 对应用户已删除 | P1 |
| AUTH-BOUNDARY-004 | 边界 | 并发登录同一账号 | P1 |
| AUTH-BOUNDARY-005 | 边界 | 并发注册同一邮箱 | P1 |

---

## 统计

| 优先级 | 数量 |
|--------|------|
| P0 | 7 |
| P1 | 13 |
| P2 | 4 |
| **总计** | **24** |
