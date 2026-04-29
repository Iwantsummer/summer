<template>
  <div class="product-card" @click="$emit('click', product)">
    <!-- 热卖标签 -->
    <div v-if="product.isHot" class="badge-hot">{{ locale === 'zh' ? '热卖' : 'Hot' }}</div>

    <!-- 产品图片区域 -->
    <div class="image-wrapper">
      <div class="product-icon">
        <span class="icon-default">{{ getCategoryIcon(product.category) }}</span>
        <span class="icon-hover">{{ getCategoryHoverIcon(product.category) }}</span>
      </div>
    </div>

    <!-- 产品信息 -->
    <div class="info">
      <span class="category-tag">{{ $t(`menu.${product.category}`) }}</span>
      <h3 class="name">{{ product.name }}</h3>
      <div class="price-wrapper">
        <span class="price">
          <span class="currency">$</span>{{ product.price }}
        </span>
        <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
          ${{ product.originalPrice }}
        </span>
      </div>
      <div class="stock-status" :class="getStockClass(product.stock)">
        <span class="stock-dot"></span>
        {{ getStockText(product.stock) }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'

const { locale } = useI18n()

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
})

defineEmits(['click'])

function getCategoryIcon(category) {
  const icons = {
    pods: '🍭',
    devices: '💨',
    accessories: '⚡',
    ejuice: '🧴'
  }
  return icons[category] || '📦'
}

function getCategoryHoverIcon(category) {
  const icons = {
    pods: '🌿',
    devices: '🔋',
    accessories: '🔌',
    ejuice: '💧'
  }
  return icons[category] || '📦'
}

function getStockClass(stock) {
  if (stock <= 0) return 'out'
  if (stock <= 20) return 'low'
  return 'available'
}

function getStockText(stock) {
  if (stock <= 0) return locale.value === 'zh' ? '缺货' : 'Out of Stock'
  if (stock <= 20) return locale.value === 'zh' ? '库存紧张' : 'Low Stock'
  return locale.value === 'zh' ? '有货' : 'In Stock'
}
</script>

<style scoped>
.product-card {
  position: relative;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  text-decoration: none;
  color: #333;
}

/* 悬浮效果 */
.product-card:hover {
  transform: translateY(-12px);
  box-shadow: 0 20px 40px rgba(0,0,0,0.15);
}

/* 热卖标签 */
.badge-hot {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #FF0000 0%, #CC0000 100%);
  color: #fff;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(255,0,0,0.3);
  z-index: 2;
}

/* 图片区域 */
.image-wrapper {
  position: relative;
  height: 200px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.product-icon {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-icon .icon-default,
.product-icon .icon-hover {
  font-size: 72px;
  transition: all 0.35s ease;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.product-icon .icon-default {
  transform: translate(-50%, -50%) scale(1);
  opacity: 1;
}

.product-icon .icon-hover {
  transform: translate(-50%, -50%) scale(0.5);
  opacity: 0;
}

.product-card:hover .product-icon .icon-default {
  transform: translate(-50%, -50%) scale(0.5);
  opacity: 0;
}

.product-card:hover .product-icon .icon-hover {
  transform: translate(-50%, -50%) scale(1);
  opacity: 1;
}

/* 产品信息 */
.info {
  padding: 20px;
}

.category-tag {
  display: inline-block;
  padding: 4px 10px;
  background: #f0f2f5;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 10px;
  transition: all 0.3s;
}

.product-card:hover .category-tag {
  background: #409eff;
  color: #fff;
}

.name {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
  line-height: 1.4;
  height: 42px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  transition: color 0.3s;
}

.product-card:hover .name {
  color: #409eff;
}

/* 价格 */
.price-wrapper {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 8px;
}

.price {
  font-size: 22px;
  font-weight: 800;
  color: #f56c6c;
  transition: all 0.3s;
}

.product-card:hover .price {
  transform: scale(1.05);
}

.price .currency {
  font-size: 14px;
  font-weight: normal;
}

.original-price {
  font-size: 14px;
  color: #bbb;
  text-decoration: line-through;
}

/* 库存状态 */
.stock-status {
  font-size: 12px;
  color: #67c23a;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stock-status.low {
  color: #e6a23c;
}

.stock-status.out {
  color: #f56c6c;
}

.stock-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

/* 悬浮时的颜色边框效果 */
.product-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #764ba2, #667eea);
  transform: scaleX(0);
  transition: transform 0.4s ease;
}

.product-card:hover::before {
  transform: scaleX(1);
}

/* 移动端适配 */
@media (max-width: 768px) {
  .product-card:hover {
    transform: translateY(-4px);
  }

  .image-wrapper {
    height: 140px;
  }

  .product-icon .icon-default,
  .product-icon .icon-hover {
    font-size: 48px;
  }

  .info {
    padding: 12px;
  }

  .category-tag {
    font-size: 11px;
    padding: 3px 8px;
  }

  .name {
    font-size: 13px;
    height: 36px;
  }

  .price {
    font-size: 18px;
  }

  .original-price {
    font-size: 12px;
  }

  .product-card::before {
    display: none;
  }
}
</style>
