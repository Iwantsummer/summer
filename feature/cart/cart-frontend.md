# 购物车模块 - 前端开发笔记

## 概述
购物车商品管理，数量修改、删除、清空

## 页面结构

### 购物车页 (Cart.vue)
```
├── 顶部导航（返回、标题 "购物车"）
├── 购物车商品列表
│   └── CartItem × N
│       ├── 商品图片
│       ├── 商品名称
│       ├── 单价
│       ├── 数量控制器（+/-按钮）
│       ├── 小计
│       └── 删除按钮
├── 空购物车提示（无商品时）
├── 底部固定栏
│   ├── 总计
│   └── 结算按钮
└── 底部导航（移动端）
```

## 运用组件

| 组件 | 说明 |
|------|------|
| Cart.vue | 购物车页面 |
| CartItem.vue | 购物车商品项 |
| QuantityControl.vue | 数量控制器（+/-按钮） |
| Navbar.vue | 顶部导航 |
| MobileNav.vue | 移动端底部标签栏 |

## 组件设计

### CartItem.vue
```vue
<template>
  <div class="cart-item">
    <img :src="item.imageUrl" :alt="item.name" class="product-image" />
    <div class="info">
      <h4>{{ item.name }}</h4>
      <p class="price">${{ item.price }}</p>
    </div>
    <div class="quantity-control">
      <button @click="decrease" :disabled="item.quantity <= 1">-</button>
      <input v-model.number="item.quantity" @change="updateQuantity" />
      <button @click="increase">+</button>
    </div>
    <div class="subtotal">
      ${{ (item.price * item.quantity).toFixed(2) }}
    </div>
    <button class="delete-btn" @click="remove">×</button>
  </div>
</template>
```

## 状态管理

### cart store
```javascript
// stores/cart.js
{
  items: [
    { productId, name, price, imageUrl, quantity }
  ],
  totalAmount: number
}

// Actions
fetchCart()              // 获取购物车
addItem(product, quantity)    // 添加商品
updateQuantity(itemId, quantity) // 更新数量
removeItem(itemId)       // 删除商品
clearCart()              // 清空购物车
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/cart | 获取购物车 |
| POST | /api/cart | 添加商品 |
| PUT | /api/cart/{itemId} | 更新数量 |
| DELETE | /api/cart/{itemId} | 删除商品 |
| DELETE | /api/cart | 清空购物车 |

## 状态
- [ ] 待开发
