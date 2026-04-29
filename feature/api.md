# VapeShop 接口文档

## 1. 通用说明

### 1.1 基础信息

| 项目 | 说明 |
|------|------|
| 基础 URL | `http://localhost:8080/api` |
| 数据格式 | JSON |
| 编码 | UTF-8 |

### 1.2 请求头

**用户端接口**
```
Content-Type: application/json
Authorization: Bearer {user_token}
```

**管理端接口**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**公开接口（无需认证）**
```
Content-Type: application/json
```

### 1.3 统一响应格式

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

**分页响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [],
    "totalElements": 100,
    "totalPages": 5,
    "number": 0,
    "size": 20
  }
}
```

### 1.4 错误响应
```json
{
  "code": 400,
  "message": "错误信息",
  "data": null
}
```

### 1.5 错误码

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 / 业务错误 |
| 401 | 未登录 / Token 过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

### 1.6 分页响应字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| content | array | 数据列表 |
| totalElements | integer | 总记录数 |
| totalPages | integer | 总页数 |
| number | integer | 当前页码（从0开始） |
| size | integer | 每页大小 |

---

## 2. 认证接口 `/api/auth`

### 2.1 用户注册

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

### 2.2 用户登录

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

### 2.3 Google OAuth 登录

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

### 2.4 获取当前用户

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

### 2.5 用户登出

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

## 3. 管理员认证接口 `/api/admin/auth`

### 3.1 管理员登录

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

### 3.2 获取当前管理员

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

### 3.3 管理员登出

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

---

## 4. 商品接口 `/api/products`

### 4.1 获取商品列表

**请求**
```
GET /api/products
Content-Type: application/json
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | integer | 否 | 页码（默认0） |
| size | integer | 否 | 每页数量（默认20） |
| category | string | 否 | 分类筛选：pods/devices/accessories/ejuice |
| keyword | string | 否 | 关键词搜索（匹配名称或描述） |

**返回参数（分页 content[]）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 商品ID |
| name | string | 商品名称 |
| description | string | 商品描述 |
| price | decimal | 商品价格 |
| category | string | 商品分类 |
| imageUrl | string | 商品主图URL |
| stock | integer | 库存数量 |
| isActive | boolean | 是否上架 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "Mango Ice Pod",
        "description": "Fresh mango with icy sensation",
        "price": 12.99,
        "category": "pods",
        "imageUrl": "https://...",
        "stock": 100,
        "isActive": true,
        "createdAt": "2024-01-01T00:00:00"
      }
    ],
    "totalElements": 50,
    "totalPages": 3,
    "number": 0,
    "size": 20
  }
}
```

---

### 4.2 获取商品详情

**请求**
```
GET /api/products/{id}
Content-Type: application/json
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 商品ID |

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 商品ID |
| name | string | 商品名称 |
| description | string | 商品描述 |
| price | decimal | 商品价格 |
| category | string | 商品分类 |
| imageUrl | string | 商品主图URL |
| images | array | 商品图片列表 |
| stock | integer | 库存数量 |
| isActive | boolean | 是否上架 |
| specs | object | 规格参数对象 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "Mango Ice Pod",
    "description": "Fresh mango with icy sensation...",
    "price": 12.99,
    "category": "pods",
    "imageUrl": "https://...",
    "images": ["https://...1", "https://...2"],
    "stock": 100,
    "isActive": true,
    "specs": {
      "nicotine": "5%",
      "puffs": 500,
      "flavor": "Mango Ice"
    },
    "createdAt": "2024-01-01T00:00:00"
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 商品不存在 |

---

### 4.3 获取分类列表

**请求**
```
GET /api/categories
Content-Type: application/json
```

**返回参数（数组）**
| 字段 | 类型 | 说明 |
|------|------|------|
| key | string | 分类标识 |
| name | string | 分类名称（中文） |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    { "key": "pods", "name": "烟弹" },
    { "key": "devices", "name": "烟杆" },
    { "key": "accessories", "name": "配件" },
    { "key": "ejuice", "name": "烟油" }
  ]
}
```

---

## 5. 购物车接口 `/api/cart`

### 5.1 获取购物车

**请求**
```
GET /api/cart
Content-Type: application/json
Authorization: Bearer {user_token}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 购物车ID |
| items | array | 购物车商品列表 |
| totalAmount | decimal | 购物车总金额 |

**items[] 返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| productId | integer | 商品ID |
| name | string | 商品名称 |
| imageUrl | string | 商品图片URL |
| price | decimal | 商品单价 |
| quantity | integer | 购买数量 |
| subtotal | decimal | 商品小计 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "items": [
      {
        "productId": 1,
        "name": "Mango Ice Pod",
        "imageUrl": "https://...",
        "price": 12.99,
        "quantity": 2,
        "subtotal": 25.98
      }
    ],
    "totalAmount": 25.98
  }
}
```

---

### 5.2 添加商品到购物车

**请求**
```
POST /api/cart
Content-Type: application/json
Authorization: Bearer {user_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | integer | 是 | 商品ID |
| quantity | integer | 是 | 数量（至少1） |

**请求示例**
```json
{
  "productId": 1,
  "quantity": 2
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 购物车ID |
| items | array | 购物车商品列表 |
| totalAmount | decimal | 购物车总金额 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "items": [...],
    "totalAmount": 38.97
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 商品不存在 |
| 400 | 库存不足 |

---

### 5.3 更新购物车商品数量

**请求**
```
PUT /api/cart/{itemId}
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| itemId | integer | 购物车项ID |

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| quantity | integer | 是 | 新数量（至少1） |

**请求示例**
```json
{
  "quantity": 3
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 购物车ID |
| items | array | 购物车商品列表 |
| totalAmount | decimal | 购物车总金额 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "items": [...],
    "totalAmount": 38.97
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 库存不足 |
| 404 | 购物车项不存在 |

---

### 5.4 删除购物车商品

**请求**
```
DELETE /api/cart/{itemId}
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| itemId | integer | 购物车项ID |

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 购物车ID |
| items | array | 购物车商品列表 |
| totalAmount | decimal | 购物车总金额 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "items": [...],
    "totalAmount": 25.98
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 购物车项不存在 |

---

### 5.5 清空购物车

**请求**
```
DELETE /api/cart
Content-Type: application/json
Authorization: Bearer {user_token}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 购物车ID |
| items | array | 空数组 |
| totalAmount | decimal | 0 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "items": [],
    "totalAmount": 0
  }
}
```

---

## 6. 地址接口 `/api/addresses`

### 6.1 获取地址列表

**请求**
```
GET /api/addresses
Content-Type: application/json
Authorization: Bearer {user_token}
```

**返回参数（数组）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 地址ID |
| name | string | 收货人姓名 |
| phone | string | 收货人电话 |
| country | string | 国家 |
| city | string | 城市 |
| district | string | 区县 |
| detail | string | 详细地址 |
| isDefault | boolean | 是否默认地址 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "phone": "+1234567890",
      "country": "US",
      "city": "New York",
      "district": "Manhattan",
      "detail": "123 Main St, Apt 4B",
      "isDefault": true
    }
  ]
}
```

---

### 6.2 新增地址

**请求**
```
POST /api/addresses
Content-Type: application/json
Authorization: Bearer {user_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | string | 是 | 收货人姓名 |
| phone | string | 是 | 收货人电话 |
| country | string | 是 | 国家 |
| city | string | 是 | 城市 |
| district | string | 否 | 区县 |
| detail | string | 是 | 详细地址 |
| isDefault | boolean | 否 | 是否默认（默认false） |

**请求示例**
```json
{
  "name": "John Doe",
  "phone": "+1234567890",
  "country": "US",
  "city": "New York",
  "district": "Manhattan",
  "detail": "123 Main St, Apt 4B",
  "isDefault": true
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 地址ID |
| name | string | 收货人姓名 |
| phone | string | 收货人电话 |
| country | string | 国家 |
| city | string | 城市 |
| district | string | 区县 |
| detail | string | 详细地址 |
| isDefault | boolean | 是否默认地址 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "phone": "+1234567890",
    "country": "US",
    "city": "New York",
    "district": "Manhattan",
    "detail": "123 Main St, Apt 4B",
    "isDefault": true
  }
}
```

---

### 6.3 更新地址

**请求**
```
PUT /api/addresses/{id}
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 地址ID |

**请求参数**
同新增地址

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 地址ID |
| name | string | 收货人姓名 |
| phone | string | 收货人电话 |
| country | string | 国家 |
| city | string | 城市 |
| district | string | 区县 |
| detail | string | 详细地址 |
| isDefault | boolean | 是否默认地址 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    ...
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 地址不存在 |

---

### 6.4 删除地址

**请求**
```
DELETE /api/addresses/{id}
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 地址ID |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 不能删除默认地址 |

---

### 6.5 设置默认地址

**请求**
```
PUT /api/addresses/{id}/default
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 地址ID |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 地址不存在 |

---

## 7. 订单接口 `/api/orders`

### 7.1 创建订单

**请求**
```
POST /api/orders
Content-Type: application/json
Authorization: Bearer {user_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| addressId | integer | 是 | 地址ID |
| paymentMethod | string | 是 | 支付方式：paypal / stripe |
| stripeToken | string | 条件 | Stripe token（信用卡支付时必填） |

**请求示例**
```json
{
  "addressId": 1,
  "paymentMethod": "paypal"
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 订单ID |
| orderNo | string | 订单号 |
| status | string | 订单状态 |
| totalAmount | decimal | 订单总金额 |
| paymentMethod | string | 支付方式 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "orderNo": "VP20240101123456",
    "status": "pending",
    "totalAmount": 38.97,
    "paymentMethod": "paypal",
    "createdAt": "2024-01-01T12:00:00"
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 地址不存在 |
| 400 | 购物车为空 |
| 400 | 库存不足 |

---

### 7.2 获取我的订单列表

**请求**
```
GET /api/orders/my
Content-Type: application/json
Authorization: Bearer {user_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | integer | 否 | 页码（默认0） |
| size | integer | 否 | 每页数量（默认20） |
| status | string | 否 | 状态筛选 |

**返回参数（分页 content[]）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 订单ID |
| orderNo | string | 订单号 |
| status | string | 订单状态 |
| totalAmount | decimal | 订单总金额 |
| items | array | 订单商品列表 |
| createdAt | datetime | 创建时间 |

**items[] 返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| productId | integer | 商品ID |
| name | string | 商品名称 |
| imageUrl | string | 商品图片URL |
| price | decimal | 商品单价 |
| quantity | integer | 购买数量 |
| subtotal | decimal | 商品小计 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "orderNo": "VP20240101123456",
        "status": "paid",
        "totalAmount": 38.97,
        "items": [
          {
            "productId": 1,
            "name": "Mango Ice Pod",
            "imageUrl": "https://...",
            "price": 12.99,
            "quantity": 3,
            "subtotal": 38.97
          }
        ],
        "createdAt": "2024-01-01T12:00:00"
      }
    ],
    "totalElements": 10,
    "totalPages": 1,
    "number": 0,
    "size": 20
  }
}
```

---

### 7.3 获取订单详情

**请求**
```
GET /api/orders/{id}
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 订单ID |

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 订单ID |
| orderNo | string | 订单号 |
| status | string | 订单状态 |
| totalAmount | decimal | 订单总金额 |
| shippingAddress | object | 收货地址信息 |
| trackingNumber | string | 物流单号 |
| paymentMethod | string | 支付方式 |
| items | array | 订单商品列表 |
| createdAt | datetime | 创建时间 |

**shippingAddress 返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| name | string | 收货人姓名 |
| phone | string | 收货人电话 |
| country | string | 国家 |
| city | string | 城市 |
| district | string | 区县 |
| detail | string | 详细地址 |

**items[] 返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| productId | integer | 商品ID |
| name | string | 商品名称 |
| imageUrl | string | 商品图片URL |
| price | decimal | 商品单价 |
| quantity | integer | 购买数量 |
| subtotal | decimal | 商品小计 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "orderNo": "VP20240101123456",
    "status": "shipped",
    "totalAmount": 38.97,
    "shippingAddress": {
      "name": "John Doe",
      "phone": "+1234567890",
      "country": "US",
      "city": "New York",
      "district": "Manhattan",
      "detail": "123 Main St, Apt 4B"
    },
    "trackingNumber": "SF123456789",
    "paymentMethod": "paypal",
    "items": [
      {
        "productId": 1,
        "name": "Mango Ice Pod",
        "imageUrl": "https://...",
        "price": 12.99,
        "quantity": 3,
        "subtotal": 38.97
      }
    ],
    "createdAt": "2024-01-01T12:00:00"
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 订单不存在 |

---

### 7.4 获取物流追踪

**请求**
```
GET /api/orders/{id}/tracking
Content-Type: application/json
Authorization: Bearer {user_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 订单ID |

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| trackingNumber | string | 物流单号 |
| status | string | 物流状态 |
| events | array | 物流事件列表 |

**events[] 返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| status | string | 物流状态描述 |
| time | string | 发生时间 |
| location | string | 发生地点 |
| description | string | 详细描述 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "trackingNumber": "SF123456789",
    "status": "in_transit",
    "events": [
      {
        "status": "已发货",
        "time": "2024-01-02 10:00:00",
        "location": "Shanghai",
        "description": "包裹已发出"
      },
      {
        "status": "运输中",
        "time": "2024-01-03 15:00:00",
        "location": "Los Angeles",
        "description": "包裹到达中转站"
      },
      {
        "status": "派送中",
        "time": "2024-01-04 09:00:00",
        "location": "New York",
        "description": "快递员正在派送"
      }
    ]
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 订单尚未发货 |
| 400 | 物流信息查询失败 |

---

## 8. 管理端接口 `/api/admin`

### 8.1 获取商品列表

**请求**
```
GET /api/admin/products
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | integer | 否 | 页码（默认0） |
| size | integer | 否 | 每页数量（默认20） |
| category | string | 否 | 分类筛选 |
| keyword | string | 否 | 关键词搜索 |

**返回参数（分页 content[]）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 商品ID |
| name | string | 商品名称 |
| price | decimal | 商品价格 |
| category | string | 商品分类 |
| stock | integer | 库存数量 |
| isActive | boolean | 是否上架 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "Mango Ice Pod",
        "price": 12.99,
        "category": "pods",
        "stock": 100,
        "isActive": true,
        "createdAt": "2024-01-01T00:00:00"
      }
    ],
    "totalElements": 50,
    "totalPages": 3,
    "number": 0,
    "size": 20
  }
}
```

---

### 8.2 创建商品

**请求**
```
POST /api/admin/products
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | string | 是 | 商品名称 |
| description | string | 否 | 商品描述 |
| price | decimal | 是 | 价格（正数） |
| category | string | 是 | 分类：pods/devices/accessories/ejuice |
| imageUrl | string | 否 | 图片URL |
| stock | integer | 是 | 库存（至少0） |
| isActive | boolean | 否 | 是否上架（默认true） |

**请求示例**
```json
{
  "name": "Mango Ice Pod",
  "description": "Fresh mango with icy sensation",
  "price": 12.99,
  "category": "pods",
  "imageUrl": "https://...",
  "stock": 100,
  "isActive": true
}
```

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 商品ID |
| name | string | 商品名称 |
| description | string | 商品描述 |
| price | decimal | 商品价格 |
| category | string | 商品分类 |
| imageUrl | string | 图片URL |
| stock | integer | 库存数量 |
| isActive | boolean | 是否上架 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "Mango Ice Pod",
    ...
  }
}
```

---

### 8.3 更新商品

**请求**
```
PUT /api/admin/products/{id}
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 商品ID |

**请求参数**
同创建商品

**返回参数**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 商品ID |
| name | string | 商品名称 |
| description | string | 商品描述 |
| price | decimal | 商品价格 |
| category | string | 商品分类 |
| imageUrl | string | 图片URL |
| stock | integer | 库存数量 |
| isActive | boolean | 是否上架 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "Mango Ice Pod",
    ...
  }
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 商品不存在 |

---

### 8.4 切换商品上下架状态

**请求**
```
PATCH /api/admin/products/{id}/status
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 商品ID |

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| isActive | boolean | 是 | 是否上架 |

**请求示例**
```json
{
  "isActive": false
}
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

### 8.5 删除商品

**请求**
```
DELETE /api/admin/products/{id}
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 商品ID |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**错误响应**
| code | message |
|------|---------|
| 404 | 商品不存在 |

---

### 8.6 获取订单列表

**请求**
```
GET /api/admin/orders
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | integer | 否 | 页码（默认0） |
| size | integer | 否 | 每页数量（默认20） |
| status | string | 否 | 状态筛选 |
| keyword | string | 否 | 关键词搜索（订单号/用户名/邮箱） |

**返回参数（分页 content[]）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 订单ID |
| orderNo | string | 订单号 |
| userName | string | 用户姓名 |
| userEmail | string | 用户邮箱 |
| status | string | 订单状态 |
| totalAmount | decimal | 订单总金额 |
| trackingNumber | string | 物流单号（可能为null） |
| paymentMethod | string | 支付方式 |
| createdAt | datetime | 创建时间 |

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "orderNo": "VP20240101123456",
        "userName": "John Doe",
        "userEmail": "john@example.com",
        "status": "paid",
        "totalAmount": 38.97,
        "trackingNumber": null,
        "paymentMethod": "paypal",
        "createdAt": "2024-01-01T12:00:00"
      }
    ],
    "totalElements": 50,
    "totalPages": 3,
    "number": 0,
    "size": 20
  }
}
```

---

### 8.7 更新订单状态

**请求**
```
PATCH /api/admin/orders/{id}/status
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 订单ID |

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | string | 是 | 新状态：paid/shipped/completed/cancelled |

**请求示例**
```json
{
  "status": "cancelled"
}
```

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 状态流转不正确 |

---

### 8.8 订单发货

**请求**
```
PATCH /api/admin/orders/{id}/ship
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**路径参数**
| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | integer | 订单ID |

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| trackingNumber | string | 是 | 物流单号 |

**请求示例**
```json
{
  "trackingNumber": "SF123456789"
}
```

**成功响应**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**错误响应**
| code | message |
|------|---------|
| 400 | 只有已付款的订单才能发货 |

---

## 9. 订单状态说明

| 状态 | 说明 | 可流转至 |
|------|------|---------|
| pending | 待付款 | paid, cancelled |
| paid | 已付款 | shipped, cancelled |
| shipped | 已发货 | completed, cancelled |
| completed | 已完成 | - |
| cancelled | 已取消 | - |

---

## 10. 支付方式说明

| 方式 | 说明 | 回调方式 |
|------|------|---------|
| paypal | PayPal 网页支付 | 前端回调 |
| stripe | Stripe 信用卡支付 | 前端回调 |
