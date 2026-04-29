# 商品模块 - 测试用例

## 1. 模块概述

### 1.1 测试范围

| 接口 | 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|------|
| 获取商品列表 | GET | /api/products | 用户端商品列表 | 否 |
| 获取商品详情 | GET | /api/products/{id} | 商品详情 | 否 |
| 获取分类列表 | GET | /api/categories | 分类列表 | 否 |
| 获取商品列表(管理端) | GET | /api/admin/products | 管理端商品列表 | 是 |
| 创建商品 | POST | /api/admin/products | 创建商品 | 是 |
| 更新商品 | PUT | /api/admin/products/{id} | 更新商品 | 是 |
| 切换上下架状态 | PATCH | /api/admin/products/{id}/status | 切换状态 | 是 |
| 删除商品 | DELETE | /api/admin/products/{id} | 删除商品 | 是 |

### 1.2 测试环境

| 项目 | 说明 |
|------|------|
| 后端地址 | http://localhost:8080 |
| 前端地址 | http://localhost:5173 |
| 数据库 | MySQL vapeshop |
| 测试工具 | curl |

---

## 2. 用户端 - 商品列表测试

### 2.1 获取商品列表

#### PROD-LIST-001: 正常获取商品列表

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-001 |
| **用例名称** | 正常获取商品列表 |
| **接口** | GET /api/products |
| **请求参数** | 无 |
| **预期结果** | HTTP 200，返回分页商品列表 |
| **验证点** | 1. response.data.content 是数组<br>2. response.data.totalElements > 0<br>3. 每个商品包含 id, name, price, category, imageUrl, stock, isActive |

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/products
```

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "content": [
      {
        "id": 1,
        "name": "Mango Ice Pod",
        "price": 12.99,
        "category": "pods",
        "imageUrl": "https://...",
        "stock": 100,
        "isActive": true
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

#### PROD-LIST-002: 分页获取

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-002 |
| **用例名称** | 分页获取商品列表 |
| **接口** | GET /api/products |
| **请求参数** | page=1, size=10 |
| **预期结果** | HTTP 200，返回第2页，每页10条 |
| **验证点** | 1. response.data.number = 1<br>2. response.data.size = 10 |

**请求示例**:
```bash
curl -X GET "http://localhost:8080/api/products?page=1&size=10"
```

---

#### PROD-LIST-003: 按分类筛选 - Pods

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-003 |
| **用例名称** | 按分类筛选 - Pods |
| **接口** | GET /api/products |
| **请求参数** | category=pods |
| **预期结果** | HTTP 200，返回分类为 pods 的商品 |
| **验证点** | 1. response.data.content 所有商品 category = "pods" |

---

#### PROD-LIST-004: 按分类筛选 - Devices

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-004 |
| **用例名称** | 按分类筛选 - Devices |
| **接口** | GET /api/products |
| **请求参数** | category=devices |
| **预期结果** | HTTP 200，返回分类为 devices 的商品 |

---

#### PROD-LIST-005: 按分类筛选 - Accessories

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-005 |
| **用例名称** | 按分类筛选 - Accessories |
| **接口** | GET /api/products |
| **请求参数** | category=accessories |
| **预期结果** | HTTP 200，返回分类为 accessories 的商品 |

---

#### PROD-LIST-006: 按分类筛选 - E-Liquid

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-006 |
| **用例名称** | 按分类筛选 - E-Liquid |
| **接口** | GET /api/products |
| **请求参数** | category=ejuice |
| **预期结果** | HTTP 200，返回分类为 ejuice 的商品 |

---

#### PROD-LIST-007: 按关键词搜索 - 按名称

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-007 |
| **用例名称** | 按关键词搜索 - 按名称匹配 |
| **接口** | GET /api/products |
| **请求参数** | keyword=Mango |
| **预期结果** | HTTP 200，返回名称包含 Mango 的商品 |
| **验证点** | response.data.content 所有商品 name 包含 "Mango" |

---

#### PROD-LIST-008: 按关键词搜索 - 按描述

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-008 |
| **用例名称** | 按关键词搜索 - 按描述匹配 |
| **接口** | GET /api/products |
| **请求参数** | keyword=fresh |
| **预期结果** | HTTP 200，返回描述包含 fresh 的商品 |

---

#### PROD-LIST-009: 组合筛选 - 分类+关键词

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-009 |
| **用例名称** | 组合筛选 - 分类+关键词 |
| **接口** | GET /api/products |
| **请求参数** | category=pods, keyword=Mango |
| **预期结果** | HTTP 200，返回分类为 pods 且名称/描述包含 Mango 的商品 |

---

#### PROD-LIST-010: 搜索无结果

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-010 |
| **用例名称** | 搜索无结果 |
| **接口** | GET /api/products |
| **请求参数** | keyword=nonexistentproduct123 |
| **预期结果** | HTTP 200，content 为空数组 |
| **验证点** | 1. response.data.content = []<br>2. response.data.totalElements = 0 |

---

#### PROD-LIST-011: 只返回已上架商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-LIST-011 |
| **用例名称** | 只返回已上架商品 |
| **接口** | GET /api/products |
| **请求参数** | 无 |
| **预期结果** | HTTP 200，所有返回商品 isActive = true |
| **验证点** | 用户端不显示下架商品 |

---

## 3. 用户端 - 商品详情测试

### 3.1 获取商品详情

#### PROD-DETAIL-001: 正常获取商品详情

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-DETAIL-001 |
| **用例名称** | 正常获取商品详情 |
| **接口** | GET /api/products/{id} |
| **路径参数** | id=1 |
| **预期结果** | HTTP 200，返回商品详情 |
| **验证点** | 1. response.data 包含完整商品信息<br>2. 包含 images 数组<br>3. 包含 specs 对象 |

---

#### PROD-DETAIL-002: 获取不存在的商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-DETAIL-002 |
| **用例名称** | 获取不存在的商品 |
| **接口** | GET /api/products/{id} |
| **路径参数** | id=99999 |
| **预期结果** | HTTP 404，商品不存在 |

---

#### PROD-DETAIL-003: 获取已下架商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-DETAIL-003 |
| **用例名称** | 获取已下架商品详情 |
| **接口** | GET /api/products/{id} |
| **前置条件** | 存在已下架商品 |
| **预期结果** | HTTP 404 或 200（但不建议用户购买） |
| **说明** | 取决于业务设计 |

---

## 4. 用户端 - 分类列表测试

### 4.1 获取分类列表

#### PROD-CAT-001: 正常获取分类列表

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-CAT-001 |
| **用例名称** | 正常获取分类列表 |
| **接口** | GET /api/categories |
| **预期结果** | HTTP 200，返回分类数组 |
| **验证点** | 1. response.data 包含 4 个分类<br>2. 包含 key: "pods", "devices", "accessories", "ejuice" |

**响应示例**:
```json
{
  "code": 200,
  "data": [
    { "key": "pods", "name": "烟弹" },
    { "key": "devices", "name": "烟杆" },
    { "key": "accessories", "name": "配件" },
    { "key": "ejuice", "name": "烟油" }
  ]
}
```

---

## 5. 管理端 - 商品管理测试

### 5.1 获取管理端商品列表

#### PROD-ADMIN-LIST-001: 正常获取管理端商品列表

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-LIST-001 |
| **用例名称** | 正常获取管理端商品列表 |
| **接口** | GET /api/admin/products |
| **请求头** | Authorization: Bearer {admin_token} |
| **预期结果** | HTTP 200，返回商品列表（含下架商品） |
| **验证点** | 管理端可见所有商品，包括 isActive=false 的 |

---

#### PROD-ADMIN-LIST-002: 无 Token 访问管理端列表

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-LIST-002 |
| **用例名称** | 无 Token 访问管理端列表 |
| **接口** | GET /api/admin/products |
| **请求头** | 无 Authorization |
| **预期结果** | HTTP 401 Unauthorized |

---

#### PROD-ADMIN-LIST-003: 普通用户 Token 访问管理端列表

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-LIST-003 |
| **用例名称** | 普通用户 Token 访问管理端列表 |
| **接口** | GET /api/admin/products |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP 403 Forbidden |

---

### 5.2 创建商品

#### PROD-ADMIN-CREATE-001: 正常创建商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-001 |
| **用例名称** | 正常创建商品 |
| **接口** | POST /api/admin/products |
| **请求头** | Authorization: Bearer {admin_token} |
| **请求参数** | `{name, description, price, category, imageUrl, stock, isActive}` |
| **预期结果** | HTTP 200，返回创建的商品 |
| **验证点** | 1. response.data.id > 0<br>2. response.data.name = 请求的 name |

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/admin/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {admin_token}" \
  -d '{
    "name": "Test Product",
    "description": "Test description",
    "price": 19.99,
    "category": "pods",
    "imageUrl": "https://example.com/image.jpg",
    "stock": 50,
    "isActive": true
  }'
```

---

#### PROD-ADMIN-CREATE-002: 缺少必填字段 name

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-002 |
| **用例名称** | 创建商品失败 - 缺少 name |
| **接口** | POST /api/admin/products |
| **请求参数** | `{price, category, stock}` (无 name) |
| **预期结果** | HTTP 400，参数校验错误 |

---

#### PROD-ADMIN-CREATE-003: 缺少必填字段 price

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-003 |
| **用例名称** | 创建商品失败 - 缺少 price |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, category, stock}` |
| **预期结果** | HTTP 400 |

---

#### PROD-ADMIN-CREATE-004: 缺少必填字段 category

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-004 |
| **用例名称** | 创建商品失败 - 缺少 category |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, price, stock}` |
| **预期结果** | HTTP 400 |

---

#### PROD-ADMIN-CREATE-005: 缺少必填字段 stock

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-005 |
| **用例名称** | 创建商品失败 - 缺少 stock |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, price, category}` |
| **预期结果** | HTTP 400 |

---

#### PROD-ADMIN-CREATE-006: price 为负数

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-006 |
| **用例名称** | 创建商品失败 - price 为负数 |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, price: -10, category, stock}` |
| **预期结果** | HTTP 400，价格必须为正数 |

---

#### PROD-ADMIN-CREATE-007: stock 为负数

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-007 |
| **用例名称** | 创建商品失败 - stock 为负数 |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, price, category, stock: -5}` |
| **预期结果** | HTTP 400 |

---

#### PROD-ADMIN-CREATE-008: 无效的 category

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-008 |
| **用例名称** | 创建商品失败 - 无效的 category |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, price, category: "invalid_category", stock}` |
| **预期结果** | HTTP 400，无效分类 |

---

#### PROD-ADMIN-CREATE-009: 默认 isActive 为 true

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-CREATE-009 |
| **用例名称** | 创建商品 - 默认上架状态 |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name, price, category, stock}` (不传 isActive) |
| **预期结果** | HTTP 200，isActive 默认 true |

---

### 5.3 更新商品

#### PROD-ADMIN-UPDATE-001: 正常更新商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-UPDATE-001 |
| **用例名称** | 正常更新商品 |
| **接口** | PUT /api/admin/products/{id} |
| **路径参数** | id=1 |
| **请求参数** | `{name: "Updated Name", price: 29.99}` |
| **预期结果** | HTTP 200，返回更新后的商品 |

---

#### PROD-ADMIN-UPDATE-002: 更新不存在的商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-UPDATE-002 |
| **用例名称** | 更新不存在的商品 |
| **接口** | PUT /api/admin/products/{id} |
| **路径参数** | id=99999 |
| **预期结果** | HTTP 404 |

---

#### PROD-ADMIN-UPDATE-003: 部分更新

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-UPDATE-003 |
| **用例名称** | 部分更新商品 - 只更新价格 |
| **接口** | PUT /api/admin/products/{id} |
| **请求参数** | `{price: 39.99}` (只传 price) |
| **预期结果** | HTTP 200，只更新 price，其他字段不变 |

---

### 5.4 切换上下架状态

#### PROD-ADMIN-STATUS-001: 上架商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-STATUS-001 |
| **用例名称** | 上架商品 |
| **接口** | PATCH /api/admin/products/{id}/status |
| **请求参数** | `{isActive: true}` |
| **预期结果** | HTTP 200 |
| **验证点** | 商品 isActive = true |

---

#### PROD-ADMIN-STATUS-002: 下架商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-STATUS-002 |
| **用例名称** | 下架商品 |
| **接口** | PATCH /api/admin/products/{id}/status |
| **请求参数** | `{isActive: false}` |
| **预期结果** | HTTP 200 |
| **验证点** | 1. 商品 isActive = false<br>2. 用户端列表不再显示该商品 |

---

#### PROD-ADMIN-STATUS-003: 切换不存在的商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-STATUS-003 |
| **用例名称** | 切换不存在商品的状态 |
| **接口** | PATCH /api/admin/products/{id}/status |
| **路径参数** | id=99999 |
| **预期结果** | HTTP 404 |

---

### 5.5 删除商品

#### PROD-ADMIN-DELETE-001: 正常删除商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-DELETE-001 |
| **用例名称** | 正常删除商品 |
| **接口** | DELETE /api/admin/products/{id} |
| **路径参数** | id=1 |
| **预期结果** | HTTP 200 |
| **说明** | 软删除，商品从列表移除但数据库保留 |

---

#### PROD-ADMIN-DELETE-002: 删除不存在的商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-ADMIN-DELETE-002 |
| **用例名称** | 删除不存在的商品 |
| **接口** | DELETE /api/admin/products/{id} |
| **路径参数** | id=99999 |
| **预期结果** | HTTP 404 |

---

## 6. 安全测试

### 6.1 SQL 注入测试

#### PROD-SEC-001: SQL 注入 - 搜索

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-SEC-001 |
| **用例名称** | 安全测试 - SQL 注入防护 |
| **接口** | GET /api/products |
| **请求参数** | keyword="' OR '1'='1" |
| **预期结果** | HTTP 200，不会执行注入 |
| **说明** | JPA 参数化查询防护 |

---

#### PROD-SEC-002: SQL 注入 - 分类参数

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-SEC-002 |
| **用例名称** | 安全测试 - 分类参数注入 |
| **接口** | GET /api/products |
| **请求参数** | category="' OR '1'='1" |
| **预期结果** | HTTP 400 或空结果 |

---

### 6.2 XSS 测试

#### PROD-SEC-003: XSS 攻击 - 商品名称

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-SEC-003 |
| **用例名称** | 安全测试 - XSS 防护 |
| **接口** | POST /api/admin/products |
| **请求参数** | `{name: "<script>alert(1)</script>", ...}` |
| **预期结果** | HTTP 200，但存储时被转义或拒绝 |
| **说明** | 取决于后端处理方式 |

---

### 6.3 权限测试

#### PROD-SEC-004: 普通用户创建商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-SEC-004 |
| **用例名称** | 安全测试 - 普通用户尝试创建商品 |
| **接口** | POST /api/admin/products |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP 403 Forbidden |

---

#### PROD-SEC-005: 普通用户删除商品

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-SEC-005 |
| **用例名称** | 安全测试 - 普通用户尝试删除商品 |
| **接口** | DELETE /api/admin/products/{id} |
| **请求头** | Authorization: Bearer {user_token} |
| **预期结果** | HTTP 403 Forbidden |

---

## 7. 性能测试

### 7.1 响应时间测试

#### PROD-PERF-001: 商品列表响应时间

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-PERF-001 |
| **用例名称** | 性能测试 - 商品列表响应时间 |
| **接口** | GET /api/products |
| **预期结果** | 响应时间 < 500ms |

---

#### PROD-PERF-002: 商品详情响应时间

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-PERF-002 |
| **用例名称** | 性能测试 - 商品详情响应时间 |
| **接口** | GET /api/products/1 |
| **预期结果** | 响应时间 < 200ms |

---

## 8. 边界测试

### 8.1 分页边界测试

#### PROD-BOUNDARY-001: 访问超出范围的页码

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-BOUNDARY-001 |
| **用例名称** | 边界测试 - 访问超出范围的页码 |
| **接口** | GET /api/products |
| **请求参数** | page=9999, size=20 |
| **预期结果** | HTTP 200，content 为空数组 |

---

#### PROD-BOUNDARY-002: size=0

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-BOUNDARY-002 |
| **用例名称** | 边界测试 - size=0 |
| **接口** | GET /api/products |
| **请求参数** | size=0 |
| **预期结果** | HTTP 200 或 400（取决于实现） |

---

#### PROD-BOUNDARY-003: size 过大

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-BOUNDARY-003 |
| **用例名称** | 边界测试 - size 过大 |
| **接口** | GET /api/products |
| **请求参数** | size=10000 |
| **预期结果** | HTTP 200，应有最大 size 限制 |

---

### 8.2 分类边界测试

#### PROD-BOUNDARY-004: 空分类

| 项目 | 内容 |
|------|------|
| **用例编号** | PROD-BOUNDARY-004 |
| **用例名称** | 边界测试 - 空分类参数 |
| **接口** | GET /api/products |
| **请求参数** | category="" |
| **预期结果** | HTTP 200，返回全部商品 |

---

## 9. 测试用例汇总

| 用例编号 | 模块 | 用例名称 | 优先级 |
|----------|------|----------|--------|
| PROD-LIST-001 | 用户端列表 | 正常获取商品列表 | P0 |
| PROD-LIST-002 | 用户端列表 | 分页获取 | P0 |
| PROD-LIST-003 | 用户端列表 | 按分类筛选-Pods | P0 |
| PROD-LIST-004 | 用户端列表 | 按分类筛选-Devices | P1 |
| PROD-LIST-005 | 用户端列表 | 按分类筛选-Accessories | P1 |
| PROD-LIST-006 | 用户端列表 | 按分类筛选-E-Liquid | P1 |
| PROD-LIST-007 | 用户端列表 | 关键词搜索-名称 | P0 |
| PROD-LIST-008 | 用户端列表 | 关键词搜索-描述 | P1 |
| PROD-LIST-009 | 用户端列表 | 组合筛选 | P1 |
| PROD-LIST-010 | 用户端列表 | 搜索无结果 | P2 |
| PROD-LIST-011 | 用户端列表 | 只返回已上架商品 | P0 |
| PROD-DETAIL-001 | 用户端详情 | 正常获取商品详情 | P0 |
| PROD-DETAIL-002 | 用户端详情 | 获取不存在的商品 | P0 |
| PROD-DETAIL-003 | 用户端详情 | 获取已下架商品 | P2 |
| PROD-CAT-001 | 用户端分类 | 正常获取分类列表 | P0 |
| PROD-ADMIN-LIST-001 | 管理端列表 | 正常获取管理端商品列表 | P0 |
| PROD-ADMIN-LIST-002 | 管理端列表 | 无Token访问 | P0 |
| PROD-ADMIN-LIST-003 | 管理端列表 | 普通用户访问 | P0 |
| PROD-ADMIN-CREATE-001 | 管理端创建 | 正常创建商品 | P0 |
| PROD-ADMIN-CREATE-002 | 管理端创建 | 缺少name | P1 |
| PROD-ADMIN-CREATE-003 | 管理端创建 | 缺少price | P1 |
| PROD-ADMIN-CREATE-004 | 管理端创建 | 缺少category | P1 |
| PROD-ADMIN-CREATE-005 | 管理端创建 | 缺少stock | P1 |
| PROD-ADMIN-CREATE-006 | 管理端创建 | price为负数 | P1 |
| PROD-ADMIN-CREATE-007 | 管理端创建 | stock为负数 | P1 |
| PROD-ADMIN-CREATE-008 | 管理端创建 | 无效category | P1 |
| PROD-ADMIN-CREATE-009 | 管理端创建 | 默认isActive为true | P2 |
| PROD-ADMIN-UPDATE-001 | 管理端更新 | 正常更新商品 | P0 |
| PROD-ADMIN-UPDATE-002 | 管理端更新 | 更新不存在的商品 | P0 |
| PROD-ADMIN-UPDATE-003 | 管理端更新 | 部分更新 | P1 |
| PROD-ADMIN-STATUS-001 | 管理端状态 | 上架商品 | P0 |
| PROD-ADMIN-STATUS-002 | 管理端状态 | 下架商品 | P0 |
| PROD-ADMIN-STATUS-003 | 管理端状态 | 切换不存在商品状态 | P1 |
| PROD-ADMIN-DELETE-001 | 管理端删除 | 正常删除商品 | P0 |
| PROD-ADMIN-DELETE-002 | 管理端删除 | 删除不存在的商品 | P1 |
| PROD-SEC-001 | 安全测试 | SQL注入-搜索 | P0 |
| PROD-SEC-002 | 安全测试 | SQL注入-分类 | P1 |
| PROD-SEC-003 | 安全测试 | XSS攻击 | P1 |
| PROD-SEC-004 | 安全测试 | 普通用户创建商品 | P0 |
| PROD-SEC-005 | 安全测试 | 普通用户删除商品 | P0 |
| PROD-PERF-001 | 性能测试 | 商品列表响应时间 | P1 |
| PROD-PERF-002 | 性能测试 | 商品详情响应时间 | P1 |
| PROD-BOUNDARY-001 | 边界测试 | 超出页码范围 | P2 |
| PROD-BOUNDARY-002 | 边界测试 | size=0 | P2 |
| PROD-BOUNDARY-003 | 边界测试 | size过大 | P2 |
| PROD-BOUNDARY-004 | 边界测试 | 空分类参数 | P2 |

---

## 10. 统计

| 优先级 | 数量 |
|--------|------|
| P0 | 20 |
| P1 | 18 |
| P2 | 9 |
| **总计** | **47** |
