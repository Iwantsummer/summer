# 商品模块 - 接口文档

## 接口列表

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/products | 获取商品列表（分页+筛选） | 否 |
| GET | /api/products/{id} | 获取商品详情 | 否 |
| GET | /api/categories | 获取分类列表 | 否 |
| GET | /api/admin/products | 获取商品列表（管理端） | 是 |
| POST | /api/admin/products | 创建商品 | 是 |
| PUT | /api/admin/products/{id} | 更新商品 | 是 |
| PATCH | /api/admin/products/{id}/status | 切换上下架状态 | 是 |
| DELETE | /api/admin/products/{id} | 删除商品 | 是 |

---

## 1. 获取商品列表（用户端）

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

## 2. 获取商品详情（用户端）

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
| specs | object | 规格参数对象（nicotine/puffs/flavor） |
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

## 3. 获取分类列表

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

## 4. 获取商品列表（管理端）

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

## 5. 创建商品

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

## 6. 更新商品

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

## 7. 切换上下架状态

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

## 8. 删除商品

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
