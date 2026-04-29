# 订单模块 - 前端开发笔记

## 概述
用户查看订单列表、订单详情、物流追踪展示

## 页面结构

### 订单列表页 (Orders.vue)
```
├── 顶部导航（标题 "我的订单"）
├── 状态筛选标签栏（横向滚动）
│   └── 全部 / 待付款 / 已付款 / 已发货 / 已完成 / 已取消
├── 订单卡片列表
│   └── OrderCard × N
│       ├── 订单号
│       ├── 订单状态标签
│       ├── 订单商品缩略图
│       ├── 商品名称（显示第一个，多个显示数量）
│       ├── 总金额
│       ├── 下单时间
│       └── 查看详情按钮
├── 空状态提示（无订单时）
└── 底部导航（移动端）
```

### 订单详情页 (OrderDetail.vue)
```
├── 顶部导航（返回、标题 "订单详情"）
├── 订单状态时间线
│   └── ●──●──●──● 形式的时间线
│       下单 → 付款 → 发货 → 签收
├── 物流信息（已发货后显示）
│   └── 物流单号（可点击查看详情）
├── 收货地址信息
├── 订单信息
│   ├── 订单号
│   ├── 下单时间
│   └── 支付方式
├── 商品列表
│   └── OrderItem × N
│       ├── 商品图片
│       ├── 商品名称
│       ├── 单价
│       ├── 数量
│       └── 小计
└── 价格明细
    ├── 商品小计
    ├── 运费
    └── 总计
```

## 运用组件

| 组件 | 说明 |
|------|------|
| Orders.vue | 订单列表页 |
| OrderDetail.vue | 订单详情页 |
| OrderCard.vue | 订单卡片组件 |
| StatusTag.vue | 状态标签组件 |
| Navbar.vue | 顶部导航 |
| MobileNav.vue | 移动端底部标签栏 |

## 组件设计

### StatusTag.vue
```vue
<template>
  <span :class="['status-tag', statusClass]">
    {{ statusText }}
  </span>
</template>

<script setup>
const props = defineProps({
  status: String
})

const statusMap = {
  pending: { text: '待付款', class: 'warning' },
  paid: { text: '已付款', class: 'info' },
  shipped: { text: '已发货', class: 'primary' },
  completed: { text: '已完成', class: 'success' },
  cancelled: { text: '已取消', class: 'danger' }
}
</script>
```

### 物流时间线组件
```vue
<template>
  <div class="tracking-timeline">
    <div v-for="(event, index) in trackingEvents" :key="index"
         :class="['timeline-item', { active: index === 0 }]">
      <div class="dot"></div>
      <div class="line" v-if="index < trackingEvents.length - 1"></div>
      <div class="content">
        <p class="status">{{ event.status }}</p>
        <p class="time">{{ event.time }}</p>
        <p class="location" v-if="event.location">{{ event.location }}</p>
      </div>
    </div>
  </div>
</template>
```

## 状态管理

### order store
```javascript
// stores/order.js
{
  orders: [
    {
      id, orderNo, status, totalAmount,
      items: [...],
      shippingAddress: {},
      trackingNumber,
      createdAt
    }
  ],
  currentOrder: null
}

// Actions
fetchOrders()              // 获取订单列表
fetchOrderDetail(id)       // 获取订单详情
fetchTracking(orderId)      // 获取物流信息
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/orders/my | 我的订单列表 |
| GET | /api/orders/{id} | 订单详情 |
| GET | /api/orders/{id}/tracking | 物流追踪 |

## 状态
- [ ] 待开发
