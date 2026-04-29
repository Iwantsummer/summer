# 商品模块 - 前端开发笔记

## 概述
商品列表浏览、商品详情展示、商品搜索筛选

## 页面结构

### 首页 (Home.vue)
```
├── 轮播 Banner
├── 分类快捷入口（Pods/Devices/Accessories/E-Liquid）
├── 热门商品推荐
└── Footer
```

### 商品列表 (Products.vue)
```
├── 顶部导航
├── 分类筛选标签栏（横向滚动）
│   └── 全部 / Pods / Devices / Accessories / E-Liquid
├── 搜索框
├── 商品网格
│   └── ProductCard × N
└── 底部导航（移动端）
```

### 商品详情弹窗 (ProductModal.vue)
```
├── 全屏弹窗
├── 图片画廊（横向滑动）
├── 商品信息
│   ├── 名称
│   ├── SKU
│   ├── 价格
│   └── 标签（分类、口味、库存状态）
├── 规格参数
│   ├── 尼古丁含量
│   ├── 口数
│   └── 其他参数
├── 数量选择器
├── 按钮组
│   ├── 加入购物车
│   └── 立即购买
└── 底部固定操作栏（移动端）
```

## 运用组件

| 组件 | 说明 |
|------|------|
| ProductCard.vue | 商品卡片（图片+名称+价格+库存） |
| ProductModal.vue | 商品详情全屏弹窗 |
| Navbar.vue | 顶部导航 |
| MobileNav.vue | 移动端底部标签栏 |

## 组件设计

### ProductCard.vue
```vue
<template>
  <div class="product-card" @click="openModal">
    <img :src="product.imageUrl" :alt="product.name" />
    <div class="info">
      <h3>{{ product.name }}</h3>
      <p class="price">${{ product.price }}</p>
      <span :class="['stock', { 'out': product.stock <= 0 }]">
        {{ product.stock > 0 ? 'In Stock' : 'Out of Stock' }}
      </span>
    </div>
  </div>
</template>
```

### ProductModal.vue
```vue
<template>
  <div class="modal-overlay" @click.self="close">
    <div class="modal-content">
      <button class="close-btn" @click="close">×</button>
      <!-- 图片画廊 -->
      <div class="gallery">
        <img v-for="(img, i) in images" :key="i" :src="img" />
      </div>
      <!-- 商品信息 -->
      <div class="details">
        <h2>{{ product.name }}</h2>
        <p class="sku">SKU: {{ product.sku }}</p>
        <p class="price">${{ product.price }}</p>
        <!-- 标签 -->
        <div class="tags">
          <span class="tag category">{{ product.category }}</span>
          <span class="tag" :class="{ 'out': !product.isActive }">
            {{ product.isActive ? 'Active' : 'Inactive' }}
          </span>
        </div>
        <!-- 规格参数 -->
        <div class="specs">
          <div v-for="spec in product.specs" :key="spec.key">
            {{ spec.key }}: {{ spec.value }}
          </div>
        </div>
        <!-- 数量选择 -->
        <div class="quantity">
          <button @click="qty > 1 && qty--">-</button>
          <input v-model.number="qty" type="number" />
          <button @click="qty++">+</button>
        </div>
        <!-- 操作按钮 -->
        <div class="actions">
          <button @click="addToCart">加入购物车</button>
          <button @click="buyNow">立即购买</button>
        </div>
      </div>
    </div>
  </div>
</template>
```

## 状态管理

### product store
```javascript
// stores/product.js
{
  products: [...],
  currentProduct: {},
  categories: ['pods', 'devices', 'accessories', 'ejuice'],
  filters: { category: '', keyword: '' }
}

// Actions
fetchProducts()        // 获取商品列表
fetchProductDetail(id) // 获取商品详情
fetchCategories()      // 获取分类
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/products | 商品列表（支持分页+筛选） |
| GET | /api/products/{id} | 商品详情 |
| GET | /api/categories | 分类列表 |

## 状态
- [ ] 待开发
