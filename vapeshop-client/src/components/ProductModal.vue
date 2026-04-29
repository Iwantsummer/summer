<template>
  <Teleport to="body">
    <div v-if="visible" class="modal-overlay" @click.self="$emit('close')">
      <div v-if="loading" class="modal-loading">
        <div class="spinner"></div>
      </div>
      <div v-else class="modal-wrapper">
        <div class="modal-content">
          <!-- 关闭按钮 -->
          <button class="close-btn" @click="$emit('close')">×</button>

          <!-- 左侧：图片画廊 -->
          <div class="product-gallery">
            <div class="gallery-main">
              <div v-if="product.isHot" class="badge-hot">{{ locale === 'zh' ? '热卖' : 'Hot' }}</div>
              <div class="product-icon-large">{{ getCategoryIcon(product.category) }}</div>
            </div>
            <div class="gallery-thumbnails">
              <div
                v-for="(thumb, index) in thumbnails"
                :key="index"
                class="thumbnail"
                :class="{ active: activeThumb === index }"
                @click="activeThumb = index"
              >
                {{ getCategoryIcon(product.category) }}
              </div>
            </div>
          </div>

          <!-- 右侧：产品信息 -->
          <div class="modal-info">
            <!-- 面包屑 -->
            <div class="breadcrumb">
              <a href="#" @click.prevent="$emit('close')">{{ $t('common.home') }}</a>
              <span>/</span>
              <a href="#" @click.prevent="$emit('close')">{{ $t('menu.products') }}</a>
              <span>/</span>
              <span>{{ $t(`menu.${product.category}`) }}</span>
            </div>

            <!-- 品牌 -->
            <div v-if="product.brand" class="product-brand">{{ product.brand }}</div>

            <!-- 商品名称 -->
            <h2 class="product-title">{{ product.name }}</h2>
            <div class="product-sku">SKU: {{ product.sku || product.id }}</div>

            <!-- 价格区域 -->
            <div class="price-section">
              <div class="price-row">
                <span class="price-currency">$</span>
                <span class="price">{{ product.price }}</span>
                <template v-if="product.originalPrice && product.originalPrice > product.price">
                  <span class="original-price">${{ product.originalPrice }}</span>
                  <span class="discount-badge">
                    {{ locale === 'zh' ? '省' : 'Save' }} ${{ (product.originalPrice - product.price).toFixed(2) }}
                  </span>
                </template>
              </div>
              <div class="price-note" v-if="product.originalPrice && product.originalPrice > product.price">
                🔥 {{ locale === 'zh' ? '限时特惠' : 'Limited Time Offer' }}
              </div>
            </div>

            <!-- 产品标签 -->
            <div class="product-tags">
              <span class="product-tag category">{{ $t(`menu.${product.category}`) }}</span>
              <span class="product-tag stock" :class="getStockClass(product.stock)">
                {{ getStockText(product.stock) }}
              </span>
            </div>

            <!-- 简短描述 -->
            <p class="description">{{ product.description || $t('product.noDescription') }}</p>

            <!-- 口味选择 -->
            <div v-if="product.flavors && product.flavors.length > 0" class="flavor-section">
              <div class="section-label">
                {{ locale === 'zh' ? '口味选择' : 'Flavor' }} <span class="selected-value">- {{ selectedFlavor || (locale === 'zh' ? '请选择' : 'Select') }}</span>
              </div>
              <div class="flavor-grid">
                <button
                  v-for="flavor in product.flavors"
                  :key="flavor"
                  class="flavor-btn"
                  :class="{ active: selectedFlavor === flavor }"
                  @click="selectedFlavor = flavor"
                >
                  {{ flavor }}
                </button>
              </div>
            </div>

            <!-- 规格参数 -->
            <div v-if="hasSpecs" class="specs-section">
              <h4>{{ $t('product.specifications') }}</h4>
              <div class="specs-grid">
                <div v-for="(value, key) in product.specs" :key="key" class="spec-item">
                  <div class="spec-icon">{{ getSpecIcon(key) }}</div>
                  <div class="spec-content">
                    <div class="spec-label">{{ getSpecLabel(key) }}</div>
                    <div class="spec-value">{{ value }}</div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 特性标签 -->
            <div class="features-row">
              <div class="feature-tag"><i class="bi bi-shield-check"></i> {{ locale === 'zh' ? '正品保证' : 'Authentic' }}</div>
              <div class="feature-tag"><i class="bi bi-truck"></i> {{ locale === 'zh' ? '全球直邮' : 'Global Shipping' }}</div>
              <div class="feature-tag"><i class="bi bi-arrow-repeat"></i> {{ locale === 'zh' ? '30天退换' : '30-Day Returns' }}</div>
              <div class="feature-tag"><i class="bi bi-lock"></i> {{ locale === 'zh' ? '隐私发货' : 'Discreet Shipping' }}</div>
            </div>

            <!-- 操作按钮区域 -->
            <div class="actions-section">
              <div class="quantity-row">
                <span class="quantity-label">{{ $t('common.quantity') }}</span>
                <div class="quantity-control">
                  <button @click="quantity > 1 && quantity--">−</button>
                  <input type="number" v-model.number="quantity" min="1" :max="product.stock" />
                  <button @click="quantity < product.stock && quantity++">+</button>
                </div>
                <span class="stock-hint">{{ $t('product.stock') }}: {{ product.stock }}</span>
              </div>

              <div class="action-buttons">
                <button class="add-to-cart-btn" @click="handleAddToCart">
                  <span>🛒</span> {{ $t('common.addToCart') }}
                </button>
                <button class="buy-now-btn" @click="handleBuyNow">
                  ⚡ {{ $t('common.buyNow') }}
                </button>
              </div>
            </div>

            <!-- 服务保障 -->
            <div class="service-badges">
              <div class="service-badge">
                <span class="check-icon">✓</span> {{ locale === 'zh' ? '100% 正品' : '100% Authentic' }}
              </div>
              <div class="service-badge">
                <span class="check-icon">✓</span> {{ locale === 'zh' ? '24小时发货' : '24H Shipping' }}
              </div>
              <div class="service-badge">
                <span class="check-icon">✓</span> {{ locale === 'zh' ? '7天无理由' : '7-Day Returns' }}
              </div>
            </div>
          </div>
        </div>

        <!-- 详细描述区域 -->
        <div v-if="product.detailDescription" class="detail-description-box">
          <h3 class="detail-title">
            <span class="title-icon">📋</span>
            {{ locale === 'zh' ? '产品详情' : 'Product Details' }}
          </h3>
          <div class="detail-content">{{ product.detailDescription }}</div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/store/cart'

const { locale } = useI18n()
const router = useRouter()
const cartStore = useCartStore()

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  product: {
    type: Object,
    default: () => ({})
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close', 'add-to-cart', 'buy-now'])

const quantity = ref(1)
const activeThumb = ref(0)
const selectedFlavor = ref('')

const thumbnails = computed(() => [0, 1, 2, 3])

const hasSpecs = computed(() => props.product.specs && Object.keys(props.product.specs).length > 0)

watch(() => [props.visible, props.product], ([newVisible, newProduct]) => {
  if (newVisible) {
    quantity.value = 1
    activeThumb.value = 0
    selectedFlavor.value = ''
    if (newProduct?.flavors && newProduct.flavors.length > 0) {
      selectedFlavor.value = newProduct.flavors[0]
    }
  }
}, { immediate: false })

function getCategoryIcon(category) {
  const icons = { pods: '🍭', devices: '💨', accessories: '⚡', ejuice: '🧴' }
  return icons[category] || '📦'
}

function getSpecIcon(key) {
  const icons = { puffs: '💨', capacity: '🧪', battery: '⚡', nicotine: '🔥', flavor: '🍬', weight: '⚖️', size: '📐' }
  return icons[key] || '📋'
}

function getSpecLabel(key) {
  const labels = {
    puffs: locale.value === 'zh' ? '口数' : 'Puffs',
    capacity: locale.value === 'zh' ? '烟油容量' : 'E-Liquid',
    battery: locale.value === 'zh' ? '电池容量' : 'Battery',
    nicotine: locale.value === 'zh' ? '尼古丁' : 'Nicotine',
    flavor: locale.value === 'zh' ? '口味' : 'Flavor',
    weight: locale.value === 'zh' ? '重量' : 'Weight',
    size: locale.value === 'zh' ? '尺寸' : 'Size'
  }
  return labels[key] || key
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

function handleAddToCart() {
  emit('add-to-cart', { product: props.product, quantity: quantity.value, flavor: selectedFlavor.value })
}

function handleBuyNow() {
  // 只有产品有flavors时才验证口味选择
  if (props.product.flavors && props.product.flavors.length > 0 && !selectedFlavor.value) {
    ElMessage.warning(locale.value === 'zh' ? '请先选择口味！' : 'Please select a flavor first!')
    return
  }
  cartStore.addItem(props.product, quantity.value, selectedFlavor.value)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车，正在跳转...' : 'Added to cart, redirecting...')
  router.push('/checkout')
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.6);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  overflow-y: auto;
}

.modal-wrapper {
  width: 100%;
  max-width: 1100px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.modal-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #409eff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  display: flex;
  overflow: hidden;
  position: relative;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.3);
}

/* 关闭按钮 */
.close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 36px;
  height: 36px;
  background: rgba(0, 0, 0, 0.08);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  color: #666;
  transition: all 0.2s;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  background: rgba(0, 0, 0, 0.15);
  color: #333;
}

/* 左侧图片 */
.product-gallery {
  width: 45%;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  display: flex;
  flex-direction: column;
  position: relative;
}

.gallery-main {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  min-height: 300px;
}

.gallery-main .badge-hot {
  position: absolute;
  top: 20px;
  left: 20px;
  background: linear-gradient(135deg, #FF0000 0%, #CC0000 100%);
  color: #fff;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(255, 0, 0, 0.3);
}

.product-icon-large {
  font-size: 160px;
  transition: transform 0.3s ease;
}

.gallery-main:hover .product-icon-large {
  transform: scale(1.05);
}

.gallery-thumbnails {
  display: flex;
  gap: 10px;
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #eee;
}

.thumbnail {
  width: 60px;
  height: 60px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
}

.thumbnail:hover,
.thumbnail.active {
  border-color: #409eff;
}

/* 右侧信息 */
.modal-info {
  width: 55%;
  padding: 32px 40px;
  overflow-y: auto;
  max-height: 80vh;
}

/* 面包屑 */
.breadcrumb {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.breadcrumb a {
  color: #666;
  text-decoration: none;
  transition: color 0.2s;
}

.breadcrumb a:hover {
  color: #409eff;
}

.product-brand {
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.product-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 6px 0;
  line-height: 1.3;
}

.product-sku {
  font-size: 12px;
  color: #999;
  margin-bottom: 16px;
}

/* 价格 */
.price-section {
  background: linear-gradient(135deg, #fff5f5 0%, #fff 100%);
  padding: 16px;
  border-radius: 10px;
  margin-bottom: 16px;
  border: 1px solid #fde8e8;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}

.price-currency {
  font-size: 16px;
  color: #f56c6c;
  font-weight: 600;
}

.price {
  font-size: 32px;
  font-weight: 800;
  color: #f56c6c;
}

.original-price {
  font-size: 16px;
  color: #999;
  text-decoration: line-through;
}

.discount-badge {
  background: #f56c6c;
  color: #fff;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
}

.price-note {
  font-size: 12px;
  color: #67c23a;
  margin-top: 6px;
}

/* 标签 */
.product-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.product-tag {
  padding: 3px 10px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
}

.product-tag.stock.available { background: #e7f7e7; color: #67c23a; }
.product-tag.stock.low { background: #fef0e7; color: #ff7f00; }
.product-tag.stock.out { background: #fef0f0; color: #f56c6c; }

.description {
  color: #555;
  line-height: 1.6;
  margin-bottom: 16px;
  font-size: 13px;
}

/* 口味 */
.flavor-section {
  margin-bottom: 16px;
}

.flavor-section .section-label {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.flavor-section .selected-value {
  color: #666;
  font-weight: normal;
}

.flavor-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.flavor-btn {
  padding: 6px 12px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s;
}

.flavor-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.flavor-btn.active {
  border-color: #409eff;
  background: #409eff;
  color: #fff;
}

/* 规格 */
.specs-section {
  background: #fafafa;
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 16px;
}

.specs-section h4 {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.specs-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.spec-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: #fff;
  border-radius: 6px;
}

.spec-icon {
  width: 32px;
  height: 32px;
  background: #f5f7fa;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.spec-content .spec-label {
  font-size: 11px;
  color: #999;
}

.spec-content .spec-value {
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

/* 特性 */
.features-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 16px;
}

.feature-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px 10px;
  background: #f0f9ff;
  color: #409eff;
  border-radius: 20px;
  font-size: 11px;
}

/* 操作区 */
.actions-section {
  padding-top: 16px;
  border-top: 1px solid #eee;
  margin-bottom: 12px;
}

.quantity-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.quantity-label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.quantity-control {
  display: flex;
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 6px;
  overflow: hidden;
}

.quantity-control button {
  width: 36px;
  height: 36px;
  border: none;
  background: #f5f5f5;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.2s;
}

.quantity-control button:hover {
  background: #409eff;
  color: #fff;
}

.quantity-control input {
  width: 50px;
  height: 36px;
  text-align: center;
  border: none;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.stock-hint {
  font-size: 11px;
  color: #999;
  margin-left: auto;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.add-to-cart-btn,
.buy-now-btn {
  flex: 1;
  padding: 12px 16px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.add-to-cart-btn {
  background: linear-gradient(135deg, #f56c6c 0%, #e64a4a 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
}

.add-to-cart-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(245, 108, 108, 0.4);
}

.buy-now-btn {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.buy-now-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

/* 服务保障 */
.service-badges {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.service-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #666;
}

.check-icon {
  color: #67c23a;
  font-weight: bold;
}

/* 详细描述 */
.detail-description-box {
  background: #fff;
  border-radius: 16px;
  padding: 24px 32px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 20px;
}

.detail-content {
  color: #555;
  line-height: 1.8;
  font-size: 14px;
  white-space: pre-wrap;
}

/* 移动端 */
@media (max-width: 768px) {
  .modal-overlay {
    padding: 0;
    align-items: flex-end;
  }

  .modal-wrapper {
    gap: 12px;
  }

  .modal-content {
    flex-direction: column;
    border-radius: 16px 16px 0 0;
    max-height: 85vh;
    overflow-y: auto;
  }

  .product-gallery {
    width: 100%;
    height: 240px;
  }

  .gallery-main {
    padding: 24px;
    min-height: auto;
  }

  .product-icon-large {
    font-size: 100px;
  }

  .gallery-thumbnails {
    padding: 12px 16px;
    overflow-x: auto;
  }

  .thumbnail {
    width: 48px;
    height: 48px;
    font-size: 22px;
    flex-shrink: 0;
  }

  .modal-info {
    width: 100%;
    padding: 20px 16px;
    max-height: none;
  }

  .product-title {
    font-size: 20px;
  }

  .price {
    font-size: 28px;
  }

  .specs-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }

  .add-to-cart-btn,
  .buy-now-btn {
    padding: 14px;
  }

  .detail-description-box {
    border-radius: 0;
    padding: 20px 16px;
  }
}
</style>
