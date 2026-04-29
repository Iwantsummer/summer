<template>
  <div class="cart-page">
    <!-- 顶部导航 -->
    <header class="main-header">
      <div class="container">
        <div class="header-content">
          <router-link to="/" class="brand-text">VapeShop</router-link>
          <div class="header-right">
            <router-link to="/products" class="continue-link">
              <i class="bi bi-arrow-left"></i>
              {{ locale === 'zh' ? '继续购物' : 'Continue Shopping' }}
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <div class="container">
      <div class="page-title">
        <h2>{{ $t('cart.title') }}</h2>
        <span class="item-count">{{ cartStore.totalQuantity }} {{ locale === 'zh' ? '件商品' : 'items' }}</span>
      </div>

      <div v-if="cartStore.items.length === 0" class="empty-cart">
        <div class="empty-icon">🛒</div>
        <h3>{{ locale === 'zh' ? '购物车是空的' : 'Your cart is empty' }}</h3>
        <p>{{ locale === 'zh' ? '快去挑选心仪的商品吧' : 'Start shopping to fill it up' }}</p>
        <el-button type="primary" size="large" @click="$router.push('/products')">
          {{ locale === 'zh' ? '去逛逛' : 'Browse Products' }}
        </el-button>
      </div>

      <div v-else class="cart-layout">
        <!-- 商品列表 -->
        <div class="cart-list">
          <div class="list-header">
            <span class="col-product">{{ locale === 'zh' ? '商品' : 'Product' }}</span>
            <span class="col-price">{{ locale === 'zh' ? '单价' : 'Price' }}</span>
            <span class="col-qty">{{ locale === 'zh' ? '数量' : 'Quantity' }}</span>
            <span class="col-subtotal">{{ locale === 'zh' ? '小计' : 'Subtotal' }}</span>
            <span class="col-action"></span>
          </div>

          <div
            v-for="item in cartStore.items"
            :key="item.id + '|' + (item.flavor || '')"
            class="cart-item"
          >
            <div class="col-product">
              <div class="item-image">
                <img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.name" />
                <div v-else class="image-placeholder">{{ getCategoryEmoji(item.name) }}</div>
              </div>
              <div class="item-detail">
                <span class="item-name">{{ item.name }}</span>
                <span v-if="item.flavor" class="item-flavor">
                  <i class="bi bi-droplet"></i> {{ item.flavor }}
                </span>
              </div>
            </div>

            <div class="col-price">
              <span class="unit-price">${{ item.price }}</span>
            </div>

            <div class="col-qty">
              <div class="qty-control">
                <button class="qty-btn" @click="() => decreaseQty(item)" :disabled="item.quantity <= 1">−</button>
                <input type="number" :value="item.quantity" readonly />
                <button class="qty-btn" @click="() => increaseQty(item)" :disabled="item.quantity >= item.stock">+</button>
              </div>
            </div>

            <div class="col-subtotal">
              <span class="item-subtotal">${{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>

            <div class="col-action">
              <button class="remove-btn" @click="() => removeItem(item.id, item.flavor)" :title="locale === 'zh' ? '删除' : 'Remove'">
                <i class="bi bi-trash3"></i>
              </button>
            </div>
          </div>

          <div class="list-footer">
            <button class="clear-btn" @click="confirmClear">
              <i class="bi bi-x-circle"></i> {{ $t('cart.clearCart') }}
            </button>
          </div>
        </div>

        <!-- 结算栏 -->
        <div class="checkout-bar">
          <div class="checkout-inner">
            <div class="summary-lines">
              <div class="summary-line">
                <span>{{ locale === 'zh' ? '商品件数' : 'Items' }}</span>
                <span>{{ cartStore.totalQuantity }}</span>
              </div>
              <div class="summary-line">
                <span>{{ locale === 'zh' ? '商品总价' : 'Subtotal' }}</span>
                <span>${{ cartStore.totalAmount.toFixed(2) }}</span>
              </div>
              <div class="summary-line">
                <span>{{ locale === 'zh' ? '运费' : 'Shipping' }}</span>
                <span class="free-shipping">{{ locale === 'zh' ? '免费' : 'Free' }}</span>
              </div>
            </div>
            <el-divider style="margin: 16px 0" />
            <div class="summary-total">
              <span>{{ locale === 'zh' ? '合计' : 'Total' }}</span>
              <span class="total-price">${{ cartStore.totalAmount.toFixed(2) }}</span>
            </div>
            <el-button type="primary" size="large" class="checkout-btn" @click="handleCheckout">
              {{ $t('common.checkout') }}
            </el-button>
            <p class="checkout-tip">
              <i class="bi bi-lock"></i> {{ locale === 'zh' ? '安全结账，保护隐私' : 'Secure checkout, privacy protected' }}
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useCartStore } from '@/store/cart'
import { useUserStore } from '@/store/user'

const { locale } = useI18n()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

function getCategoryEmoji(name) {
  if (!name) return '📦'
  const n = name.toLowerCase()
  if (n.includes('pod') || n.includes('烟弹')) return '🍭'
  if (n.includes('device') || n.includes('烟杆')) return '💨'
  if (n.includes('juice') || n.includes('烟油')) return '🧴'
  return '⚡'
}

function increaseQty(item) {
  if (item.quantity < item.stock) {
    cartStore.updateQuantity(item.id, item.flavor, item.quantity + 1)
  }
}

function decreaseQty(item) {
  if (item.quantity > 1) {
    cartStore.updateQuantity(item.id, item.flavor, item.quantity - 1)
  }
}

function removeItem(id, flavor) {
  cartStore.removeItem(id, flavor)
}

async function confirmClear() {
  try {
    await ElMessageBox.confirm(
      locale.value === 'zh' ? '确定要清空购物车吗？' : 'Are you sure you want to clear the cart?',
      locale.value === 'zh' ? '提示' : 'Confirm',
      { confirmButtonText: locale.value === 'zh' ? '确定' : 'Yes', cancelButtonText: locale.value === 'zh' ? '取消' : 'Cancel', type: 'warning' }
    )
    cartStore.clearCart()
  } catch {}
}

function handleCheckout() {
  if (!userStore.isLoggedIn) {
    router.push('/login?redirect=/cart')
    return
  }
  router.push('/checkout')
}
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* ---- 导航 ---- */
.main-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 20px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0;
}

.brand-text {
  font-size: 22px;
  font-weight: 800;
  color: #409eff;
  text-decoration: none;
}

.header-right { display: flex; align-items: center; gap: 16px; }

.continue-link {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s;
}
.continue-link:hover { color: #409eff; }

/* ---- 页面标题 ---- */
.page-title {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding: 28px 0 20px;
}

.page-title h2 {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
}

.item-count {
  font-size: 13px;
  color: #999;
}

/* ---- 空购物车 ---- */
.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  text-align: center;
}

.empty-icon { font-size: 72px; margin-bottom: 16px; }

.empty-cart h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px;
}

.empty-cart p {
  color: #999;
  margin: 0 0 24px;
  font-size: 14px;
}

/* ---- 布局 ---- */
.cart-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
  padding-bottom: 40px;
}

/* ---- 商品列表 ---- */
.cart-list {
  flex: 1;
  min-width: 0;
}

.list-header {
  display: grid;
  grid-template-columns: 3fr 1fr 1fr 1fr 40px;
  gap: 12px;
  padding: 10px 16px;
  background: #fafafa;
  border-radius: 10px 10px 0 0;
  font-size: 12px;
  font-weight: 600;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.list-footer {
  padding: 12px 16px;
  background: #fff;
  border-radius: 0 0 10px 10px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
}

.cart-item {
  display: grid;
  grid-template-columns: 3fr 1fr 1fr 1fr 40px;
  gap: 12px;
  align-items: center;
  padding: 16px;
  background: #fff;
  border-bottom: 1px solid #f5f5f5;
  transition: box-shadow 0.2s;
}
.cart-item:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  position: relative;
  z-index: 1;
}

/* 商品列 */
.col-product {
  display: flex;
  align-items: center;
  gap: 14px;
}

.item-image {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  overflow: hidden;
  flex-shrink: 0;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #f0f0f0;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  font-size: 28px;
}

.item-detail {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-flavor {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #1677ff;
  background: #e6f4ff;
  padding: 2px 8px;
  border-radius: 4px;
  width: fit-content;
}

/* 价格列 */
.col-price, .col-subtotal {
  text-align: center;
}

.unit-price {
  font-size: 14px;
  color: #666;
}

.item-subtotal {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
}

/* 数量控制 */
.col-qty { display: flex; justify-content: center; }

.qty-control {
  display: flex;
  align-items: center;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
}

.qty-btn {
  width: 32px;
  height: 34px;
  border: none;
  background: #fafafa;
  cursor: pointer;
  font-size: 16px;
  color: #666;
  transition: all 0.15s;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qty-btn:hover:not(:disabled) {
  background: #409eff;
  color: #fff;
}
.qty-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.qty-control input {
  width: 40px;
  height: 34px;
  border: none;
  border-left: 1px solid #e8e8e8;
  border-right: 1px solid #e8e8e8;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  background: #fff;
}

/* 删除按钮 */
.col-action { display: flex; justify-content: center; }

.remove-btn {
  width: 34px;
  height: 34px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 16px;
  color: #bfbfbf;
  border-radius: 6px;
  transition: all 0.15s;
  display: flex;
  align-items: center;
  justify-content: center;
}
.remove-btn:hover {
  background: #fff1f0;
  color: #ff4d4f;
}

/* 清空购物车 */
.clear-btn {
  border: none;
  background: transparent;
  cursor: pointer;
  color: #999;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: color 0.15s;
  padding: 4px 8px;
  border-radius: 4px;
}
.clear-btn:hover { color: #ff4d4f; background: #fff1f0; }

/* ---- 结算栏 ---- */
.checkout-bar {
  width: 320px;
  flex-shrink: 0;
  position: sticky;
  top: 80px;
}

.checkout-inner {
  background: #fff;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.summary-lines { display: flex; flex-direction: column; gap: 12px; }

.summary-line {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #666;
}

.free-shipping {
  color: #52c41a;
  font-weight: 600;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.total-price {
  font-size: 24px;
  font-weight: 800;
  color: #f51900;
}

.checkout-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 700;
  border-radius: 10px;
  margin-top: 16px;
  background: linear-gradient(135deg, #409eff, #337ecc);
  border: none;
  box-shadow: 0 4px 14px rgba(64, 158, 255, 0.35);
  transition: all 0.2s;
}
.checkout-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.45);
}

.checkout-tip {
  text-align: center;
  font-size: 11px;
  color: #999;
  margin: 10px 0 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

/* ---- 响应式 ---- */
@media (max-width: 768px) {
  .cart-layout { flex-direction: column; }
  .checkout-bar { width: 100%; position: static; }
  .list-header { display: none; }
  .cart-item {
    grid-template-columns: 1fr auto;
    grid-template-rows: auto auto;
    gap: 8px;
  }
  .col-product { grid-column: 1; grid-row: 1; }
  .col-qty { grid-column: 1; grid-row: 2; justify-content: flex-start; }
  .col-price { display: none; }
  .col-subtotal { grid-column: 2; grid-row: 1; text-align: right; }
  .col-action { grid-column: 2; grid-row: 2; }
  .item-subtotal { font-size: 16px; }
}
</style>
