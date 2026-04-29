# 购物车模块 - 接口文档

## 接口列表

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/cart | 获取购物车 | 是 |
| POST | /api/cart | 添加商品到购物车 | 是 |
| PUT | /api/cart/{itemId} | 更新购物车商品数量 | 是 |
| DELETE | /api/cart/{itemId} | 删除购物车商品 | 是 |
| DELETE | /api/cart | 清空购物车 | 是 |

---

## 1. 获取购物车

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
| subtotal | decimal | 商品小计（price × quantity） |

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

## 2. 添加商品到购物车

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

## 3. 更新购物车商品数量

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

## 4. 删除购物车商品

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

## 5. 清空购物车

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
