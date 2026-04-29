# 地址管理模块 - 接口文档

## 接口列表

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/addresses | 获取地址列表 | 是 |
| POST | /api/addresses | 新增地址 | 是 |
| PUT | /api/addresses/{id} | 更新地址 | 是 |
| DELETE | /api/addresses/{id} | 删除地址 | 是 |
| PUT | /api/addresses/{id}/default | 设置默认地址 | 是 |

---

## 1. 获取地址列表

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

## 2. 新增地址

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

## 3. 更新地址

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
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | string | 是 | 收货人姓名 |
| phone | string | 是 | 收货人电话 |
| country | string | 是 | 国家 |
| city | string | 是 | 城市 |
| district | string | 否 | 区县 |
| detail | string | 是 | 详细地址 |
| isDefault | boolean | 否 | 是否默认 |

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

## 4. 删除地址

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

## 5. 设置默认地址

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
