# 支付模块 API 文档

## 1. 接口概览

| 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|
| POST | /api/payments/create | 创建支付 | 用户 |
| GET | /api/payments/order/{orderId} | 查询支付状态 | 用户 |
| GET | /api/payments/{method}/return | 支付回调（同步） | 公开 |
| POST | /api/payments/{method}/notify | 支付通知（异步） | 公开 |
| POST | /api/payments/paypal/capture | PayPal 支付捕获 | 用户 |
| POST | /api/payments/stripe/confirm | Stripe 支付确认 | 用户 |

---

## 2. 创建支付

### 2.1 请求

```
POST /api/payments/create
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体：**

```json
{
  "orderId": 123,
  "paymentMethod": "paypal" | "stripe"
}
```

### 2.2 响应

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": 123,
    "paymentMethod": "paypal",
    "paymentInfo": {
      // PayPal: 跳转链接
      "approvalUrl": "https://www.sandbox.paypal.com/...",

      // Stripe: PaymentIntent 信息
      "clientSecret": "pi_xxx_secret_xxx",
      "publishableKey": "pk_test_xxx"
    }
  }
}
```

**失败响应 (400):**

```json
{
  "code": 400,
  "message": "Order not found or payment method not supported",
  "data": null
}
```

---

## 3. 查询支付状态

### 3.1 请求

```
GET /api/payments/order/{orderId}
Authorization: Bearer {token}
```

### 3.2 响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": 123,
    "paymentMethod": "paypal",
    "paymentStatus": "PENDING" | "SUCCESS" | "FAILED" | "REFUNDED",
    "transactionId": "PAYID-xxx",
    "amount": 99.99,
    "currency": "USD",
    "paidAt": "2024-01-15T10:30:00Z"
  }
}
```

---

## 4. 支付方式特定接口

### 4.1 PayPal - 支付捕获

```
POST /api/payments/paypal/capture
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体：**

```json
{
  "orderId": 123,
  "paypalOrderId": "PAYID-xxx"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "captureId": "xxx",
    "status": "COMPLETED"
  }
}
```

### 4.2 PayPal - 回调 (同步)

```
GET /api/payments/paypal/return?token=xxx&PayerID=xxx&orderId=xxx
```

**响应：** 重定向到前端结果页

### 4.3 Stripe - 确认支付

```
POST /api/payments/stripe/confirm
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体：**

```json
{
  "orderId": 123,
  "paymentIntentId": "pi_xxx",
  "paymentMethodId": "pm_xxx"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "paymentIntentId": "pi_xxx",
    "status": "succeeded"
  }
}
```

### 4.4 Stripe - Webhook

```
POST /api/payments/stripe/webhook
Content-Type: application/json
Stripe-Signature: {signature}
```

**Webhook 事件类型：**

| 事件 | 说明 |
|------|------|
| payment_intent.succeeded | 支付成功 |
| payment_intent.payment_failed | 支付失败 |
| charge.refunded | 退款 |

---

## 5. 支付状态枚举

| 状态 | 说明 | 订单状态 |
|------|------|----------|
| PENDING | 等待支付 | pending |
| SUCCESS | 支付成功 | paid |
| FAILED | 支付失败 | pending |
| REFUNDED | 已退款 | paid |

---

## 6. 错误码

| 错误码 | HTTP状态码 | 说明 |
|--------|------------|------|
| PAYMENT_METHOD_NOT_SUPPORTED | 400 | 不支持的支付方式 |
| ORDER_NOT_FOUND | 404 | 订单不存在 |
| ORDER_ALREADY_PAID | 400 | 订单已支付 |
| PAYMENT_CREATE_FAILED | 500 | 创建支付失败 |
| PAYMENT_VERIFY_FAILED | 400 | 支付验证失败 |
| PAYMENT_CAPTURE_FAILED | 500 | 支付捕获失败 |
| PAYMENT_TIMEOUT | 400 | 支付超时 |
| INVALID_SIGNATURE | 400 | 签名验证失败 |

---

## 7. 支付金额限制

| 支付方式 | 最小金额 | 最大金额 | 币种 |
|----------|----------|----------|------|
| PayPal | 0.01 | 无限 | USD/EUR/GBP |
| Stripe | 0.50 | 999999.99 | USD/EUR |

---

## 8. Webhook 安全

### 8.1 Stripe Signature 验证

```java
@PostMapping("/stripe/webhook")
public void handleStripeWebhook(@RequestBody String payload,
                                  @RequestHeader("Stripe-Signature") String sig) {
    Event event = Webhook.constructEvent(payload, sig, webhookSecret);
    // 验证失败会抛出异常
}
```

### 8.2 PayPal Webhook 验证

```java
// 使用 PayPal SDK 验证 webhook
BOOLEAN verified = payPalClient.execute(webhookVerificationRequest).result();
```

---

## 9. 响应时间要求

| 接口 | 最大响应时间 |
|------|-------------|
| 创建支付 | 5s |
| 查询支付状态 | 2s |
| 同步回调 | 3s |
| 异步通知处理 | 10s |

---

## 10. 重试机制

### 10.1 支付创建失败

- 前端最多重试 3 次
- 每次间隔 2 秒
- 超过次数提示用户稍后重试

### 10.2 回调通知失败

- PayPal：自动重试直到成功
- Stripe：自动重试，使用指数退避
