# 移动端适配 - 前端开发笔记

## 概述
响应式布局、移动端导航、特定组件适配

## 响应式断点

```css
/* 移动端 */
@media (max-width: 767px) { }

/* 平板/桌面端 */
@media (min-width: 768px) { }
```

## 移动端导航结构

### 顶部固定导航栏（60px）
```
├── Logo / 品牌名
├── 语言切换下拉框
└── 用户菜单 / 登录按钮
```

### 横向菜单标签栏（位于导航栏下方，50px）
```
├── 首页 (Home)
├── 产品 (Products)
├── 购物车 (Cart)
├── 订单 (Orders)
└── 账户 (Account)
```

## 移动端特定样式

### 基础配置
```css
* {
  -webkit-tap-highlight-color: transparent;
  -webkit-touch-callout: none;
}

body {
  overflow-x: hidden;
}
```

### 按钮尺寸
```css
button, .btn {
  min-height: 44px; /* 触摸友好 */
  min-width: 44px;
}
```

## 移动端组件适配

### 商品网格
```css
.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr); /* 移动端2列 */
  gap: 12px;
}

@media (min-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr); /* 桌面端4列 */
    gap: 20px;
  }
}
```

### 商品详情弹窗（移动端全屏）
```css
.product-modal .modal-content {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  border-radius: 0;
  overflow-y: auto;
}

@media (min-width: 768px) {
  .product-modal .modal-content {
    position: relative;
    width: 800px;
    max-height: 90vh;
    border-radius: 12px;
  }
}
```

### 底部固定操作栏
```css
.fixed-bottom-bar {
  position: fixed;
  bottom: 50px; /* 留出标签栏空间 */
  left: 0;
  right: 0;
  height: 60px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  z-index: 100;
}
```

### 分类筛选栏（横向滚动）
```css
.category-tabs {
  display: flex;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none; /* Firefox */
}

.category-tabs::-webkit-scrollbar {
  display: none; /* Chrome/Safari */
}
```

## 移动端页面结构

### Home.vue
```
├── 顶部导航（固定）
├── Banner 轮播
├── 分类快捷入口（横向滚动）
├── 热门商品（2列网格）
└── 底部标签栏（固定）
```

### Products.vue
```
├── 顶部导航（固定）
├── 搜索框
├── 分类筛选标签（横向滚动）
├── 商品网格（2列）
└── 底部标签栏（固定）
```

### ProductModal.vue
```
├── 关闭按钮
├── 图片画廊（全宽）
├── 商品信息
├── 规格参数
└── 底部固定操作栏
    ├── 数量选择
    ├── 加入购物车
    └── 立即购买
```

### Cart.vue
```
├── 顶部导航（固定，返回）
├── 商品列表（单列）
├── 价格汇总
└── 底部固定结算栏
```

## 状态
- [ ] 待开发
