# 结算支付模块 - 前端开发笔记

## 概述
结算页地址选择、支付方式选择、订单确认，集成 PayPal 和 Stripe 支付

## 页面结构

### 结算页 (Checkout.vue)
```
├── 顶部导航（返回、标题 "结算"）
├── 商品摘要（购物车商品列表）
├── 收货地址选择
│   ├── 下拉选择已有地址
│   └── 或输入新地址
├── 支付方式选择
│   ├── PayPal
│   └── 信用卡（Stripe）
├── 价格明细
│   ├── 商品小计
│   ├── 运费
│   └── 总计
├── 提交订单按钮
└── 底部导航（移动端）
```

## 运用组件

| 组件 | 说明 |
|------|------|
| Checkout.vue | 结算页 |
| AddressCard.vue | 地址卡片（选择展示） |
| PaymentSelector.vue | 支付方式选择器 |
| Navbar.vue | 顶部导航 |
| MobileNav.vue | 移动端底部标签栏 |

## 对接第三方：PayPal

### 流程
```
1. 用户选择 PayPal 支付
2. 前端调用后端创建订单，获取 orderId
3. 前端调用 PayPal SDK 创建订单
4. PayPal 跳转授权页面
5. 用户授权后，PayPal 返回 captureId
6. 前端将 captureId 发送到后端验证
7. 后端验证并更新订单状态
```

### 关键代码
```html
<!-- index.html 引入 PayPal SDK -->
<script src="https://www.paypal.com/sdk/js?client-id=YOUR_CLIENT_ID"></script>
```

```javascript
// Checkout.vue
import { loadScript } from '@paypal/paypal-js'

const initPayPal = () => {
  window.paypal.Buttons({
    createOrder: (data, actions) => {
      // 1. 先在后端创建订单
      return createOrderOnBackend().then(order => {
        // 2. 返回 PayPal order ID
        return actions.order.create({
          purchase_units: [{
            amount: {
              value: order.totalAmount
            }
          }]
        })
      })
    },
    onApprove: (data, actions) => {
      // 3. 支付成功后，发送 captureId 到后端验证
      return actions.order.capture().then(details => {
        return verifyPaymentOnBackend({
          orderId: data.orderID,
          captureId: details.purchase_units[0].payments.captures[0].id
        })
      })
    },
    onError: (err) => {
      console.error('PayPal Error:', err)
    }
  }).render('#paypal-button-container')
}
```

## 对接第三方：Stripe

### 流程
```
1. 用户选择信用卡支付
2. 前端加载 Stripe.js
3. 用户输入卡号等信息，Stripe 生成 cardToken
4. 前端将 cardToken + 订单信息发送到后端
5. 后端调用 Stripe API 创建支付
6. 后端更新订单状态
```

### 关键代码
```html
<!-- index.html 引入 Stripe.js -->
<script src="https://js.stripe.com/v3/"></script>
```

```javascript
// Checkout.vue
import { loadStripe } from '@stripe/stripe-js'

const stripe = await loadStripe('YOUR_PUBLISHABLE_KEY')

const handleStripePayment = async () => {
  // 1. 获取 card element
  const { token, error } = await stripe.createToken(cardElement)

  if (error) {
    console.error('Stripe Error:', error)
    return
  }

  // 2. 发送到后端处理支付
  await submitOrder({
    addressId: selectedAddress.id,
    paymentMethod: 'stripe',
    stripeToken: token.id
  })
}
```

## 状态管理

### order store
```javascript
// stores/order.js
{
  currentOrder: null
}

// Actions
createOrder(data) // 创建订单
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/orders | 创建订单 |

## 状态
- [ ] 待开发
