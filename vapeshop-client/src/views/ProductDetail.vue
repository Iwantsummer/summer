<template>
  <div class="product-detail">
    <header class="header">
      <div class="container">
        <div class="header-content">
          <h1 class="logo" @click="$router.push('/')">VapeShop</h1>
          <div class="header-actions">
            <el-select v-model="locale" @change="changeLocale" style="width: 100px">
              <el-option label="中文" value="zh" />
              <el-option label="English" value="en" />
            </el-select>
            <router-link to="/cart" class="cart-btn">
              <el-badge :value="cartStore.totalQuantity" :hidden="cartStore.totalQuantity === 0">
                <el-icon :size="24"><ShoppingCart /></el-icon>
              </el-badge>
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <div class="container">
      <div v-loading="loading" class="content">
        <template v-if="product">
          <el-button @click="$router.back()">{{ $t('common.back') }}</el-button>
          <div class="detail-grid">
            <div class="image-section">
              <el-image :src="product.imageUrl || '/placeholder.png'" fit="contain" class="main-image">
                <template #error><div class="image-error">No Image</div></template>
              </el-image>
            </div>
            <div class="info-section">
              <h2>{{ product.name }}</h2>
              <p class="category">{{ $t(`menu.${product.category}`) }}</p>
              <p class="price">${{ product.price }}</p>
              <div class="stock-info">
                <span :class="product.stock > 0 ? 'in-stock' : 'out-of-stock'">
                  {{ product.stock > 0 ? $t('product.inStock') : $t('product.outOfStock') }}
                </span>
                <span>{{ $t('product.stock') }}: {{ product.stock }}</span>
              </div>
              <p class="description">{{ product.description }}</p>
              <div class="actions">
                <el-input-number v-model="quantity" :min="1" :max="product.stock" />
                <el-button type="primary" size="large" :disabled="product.stock === 0" @click="handleAddToCart">
                  {{ $t('common.addToCart') }}
                </el-button>
              </div>
            </div>
          </div>
        </template>
        <div v-else class="no-data">{{ $t('common.noData') }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { productApi } from '@/api'
import { useCartStore } from '@/store/cart'

const { locale } = useI18n()
const route = useRoute()
const cartStore = useCartStore()

const loading = ref(false)
const product = ref(null)
const quantity = ref(1)

function changeLocale(lang) {
  locale.value = lang
  localStorage.setItem('locale', lang)
}

async function fetchProduct() {
  loading.value = true
  try {
    product.value = await productApi.getById(Number(route.params.id))
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function handleAddToCart() {
  cartStore.addItem(product.value, quantity.value)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车' : 'Added to cart')
}

onMounted(fetchProduct)
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  padding: 16px 0;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-btn {
  color: #333;
}

.content {
  padding: 20px 0;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  margin-top: 20px;
}

.main-image {
  width: 100%;
  height: 400px;
  background: #f5f7fa;
  border-radius: 8px;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.info-section h2 {
  font-size: 28px;
  margin-bottom: 8px;
}

.category {
  color: #999;
  margin-bottom: 16px;
}

.price {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 16px;
}

.stock-info {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.in-stock {
  color: #67c23a;
}

.out-of-stock {
  color: #f56c6c;
}

.description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 24px;
}

.actions {
  display: flex;
  gap: 16px;
  align-items: center;
}

.no-data {
  text-align: center;
  padding: 60px;
  color: #999;
}
</style>
