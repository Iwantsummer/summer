# 用户认证模块 - 接口文档

## 接口列表

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | 否 |
| POST | /api/auth/login | 用户登录 | 否 |
| POST | /api/auth/google | Google OAuth 登录 | 否 |
| GET | /api/auth/me | 获取当前用户 | 是 |
| POST | /api/auth/logout | 用户登出 | 是 |
| POST | /api/admin/auth/login | 管理员登录 | 否 |
| GET | /api/admin/auth/me | 获取当前管理员 | 是 |
| POST | /api/admin/auth/logout | 管理员登出 | 是 |

---

## 1. 用户注册

**请求**
```
POST /api/auth/register
Content-Type: application/json
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | string | 是 | 用户姓名 |
| email | string | 是 | 用户邮箱 |
| password | string | 是 | 密码（至少6位） |

**请求示例**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 用户ID |
| name | string | 用户姓名 |
| email | string | 用户邮箱 |
| token | string | JWT Token |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "token": "eyJhbGciOiJIUzI1NiIs..."
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 邮箱已被注册 |
| 400 | 参数错误 |

---

## 2. 用户登录

**请求**
```
POST /api/auth/login
Content-Type: application/json
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| email | string | 是 | 用户邮箱 |
| password | string | 是 | 密码 |

**请求示例**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 用户ID |
| name | string | 用户姓名 |
| email | string | 用户邮箱 |
| avatar | string | 用户头像URL |
| token | string | JWT Token |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "avatar": "https://...",
    "token": "eyJhbGciOiJIUzI1NiIs..."
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 用户不存在 |
| 400 | 密码错误 |

---

## 3. Google OAuth 登录

**请求**
```
POST /api/auth/google
Content-Type: application/json
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| token | string | 是 | Google ID Token |

**请求示例**
```json
{
  "token": "google_id_token_here"
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 用户ID |
| name | string | 用户姓名 |
| email | string | 用户邮箱 |
| avatar | string | 用户头像URL |
| token | string | JWT Token |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "avatar": "https://...",
    "token": "eyJhbGciOiJIUzI1NiIs..."
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | Google token 无效 |
| 400 | 用户已被其他账号关联 |

---

## 4. 获取当前用户

**请求**
```
GET /api/auth/me
Content-Type: application/json
Authorization: Bearer {user_token}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 用户ID |
| name | string | 用户姓名 |
| email | string | 用户邮箱 |
| avatar | string | 用户头像URL |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "avatar": "https://..."
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 401 | Token 已过期 |
| 401 | 用户不存在 |

---

## 5. 用户登出

**请求**
```
POST /api/auth/logout
Content-Type: application/json
Authorization: Bearer {user_token}
```

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

---

## 6. 管理员登录

**请求**
```
POST /api/admin/auth/login
Content-Type: application/json
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | string | 是 | 管理员用户名 |
| password | string | 是 | 密码 |

**请求示例**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 管理员ID |
| username | string | 管理员用户名 |
| name | string | 管理员姓名 |
| email | string | 管理员邮箱 |
| token | string | JWT Token |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "name": "Administrator",
    "email": "admin@vapeshop.com",
    "token": "eyJhbGciOiJIUzI1NiIs..."
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 用户名或密码错误 |

---

## 7. 获取当前管理员

**请求**
```
GET /api/admin/auth/me
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 管理员ID |
| username | string | 管理员用户名 |
| name | string | 管理员姓名 |
| email | string | 管理员邮箱 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "name": "Administrator",
    "email": "admin@vapeshop.com"
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 401 | Token 已过期 |

---

## 8. 管理员登出

**请求**
```
POST /api/admin/auth/logout
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```
