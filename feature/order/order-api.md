# 订单模块 - 接口文档

## 接口列表

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/orders | 创建订单 | 是 |
| GET | /api/orders/my | 获取我的订单列表 | 是 |
| GET | /api/orders/{id} | 获取订单详情 | 是 |
| GET | /api/orders/{id}/tracking | 获取物流追踪 | 是 |
| GET | /api/admin/orders | 获取订单列表（管理端） | 是 |
| PATCH | /api/admin/orders/{id}/status | 更新订单状态 | 是 |
| PATCH | /api/admin/orders/{id}/ship | 订单发货 | 是 |

---

## 1. 创建订单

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
| orderNo | string | 订单号（格式：VP+时间戳） |
| status | string | 订单状态（初始为 pending） |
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

## 2. 获取我的订单列表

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
| status | string | 否 | 状态筛选：pending/paid/shipped/completed/cancelled |

**返回参数（分页 content[]）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | integer | 订单ID |
| orderNo | string | 订单号 |
| status | string | 订单状态 |
| totalAmount | decimal | 订单总金额 |
| items | array | 订单商品简要列表（仅包含商品名称、数量、小计） |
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

## 3. 获取订单详情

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
| trackingNumber | string | 物流单号（已发货后有值） |
| paymentMethod | string | 支付方式 |
| items | array | 订单商品完整列表 |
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

## 4. 获取物流追踪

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
| status | string | 物流整体状态 |
| events | array | 物流事件时间线（按时间倒序） |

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

## 5. 获取订单列表（管理端）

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
| keyword | string | 否 | 关键词搜索（匹配订单号/用户姓名/用户邮箱） |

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

## 6. 更新订单状态（管理端）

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

**状态流转规则**
| 当前状态 | 可流转至 |
|---------|---------|
| pending | paid, cancelled |
| paid | shipped, cancelled |
| shipped | completed, cancelled |
| completed | - |
| cancelled | - |

---

## 7. 订单发货（管理端）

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
