# 结算支付模块 - 接口文档

## 接口列表

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/orders | 创建订单（结算） | 是 |

---

## 1. 创建订单（结算）

**请求**
```
POST /api/orders
Content-Type: application/json
Authorization: Bearer {user_token}
```

**请求参数**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| addressId | integer | 是 | 收货地址ID |
| paymentMethod | string | 是 | 支付方式：paypal / stripe |
| stripeToken | string | 条件 | Stripe token（stripe支付时必填） |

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
| 400 | 地址不存在或不属于当前用户 |
| 400 | 购物车为空 |
| 400 | 库存不足（某商品库存不够） |

---

## 支付流程说明

### PayPal 支付流程

```
1. 前端调用 POST /api/orders 创建订单，获取 orderId
2. 前端调用 PayPal SDK，用 orderId 发起支付
3. 用户在 PayPal 完成授权
4. PayPal 回调前端，发送 payment 信息
5. 前端将 payment 信息发送到后端验证
6. 后端调用 PayPal API 验证 payment
7. 验证成功后，更新订单状态为 paid
```

### Stripe 信用卡支付流程

```
1. 前端加载 Stripe.js，获取用户输入的卡信息
2. Stripe 生成 cardToken（或 paymentMethod）
3. 前端调用 POST /api/orders，body 中包含 stripeToken
4. 后端创建订单（status=pending）
5. 后端调用 Stripe API，使用 stripeToken 创建 PaymentIntent
6. Stripe 完成扣款
7. 后端更新订单状态为 paid
```

---

## 订单状态流转

| 状态 | 说明 | 可流转至 |
|------|------|---------|
| pending | 待付款 | paid, cancelled |
| paid | 已付款 | shipped, cancelled |
| shipped | 已发货 | completed, cancelled |
| completed | 已完成 | - |
| cancelled | 已取消 | - |
