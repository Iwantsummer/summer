<template>
  <div class="products-page">
    <!-- 顶部导航 -->
    <header class="main-header">
      <div class="container">
        <div class="header-content">
          <div class="header-logo">
            <router-link to="/" class="brand-text">VapeShop</router-link>
          </div>

          <ul class="main-menu">
            <li>
              <router-link to="/products">{{ $t('menu.allProducts') }}</router-link>
            </li>
            <li>
              <a href="#">
                {{ $t('menu.pods') }} <span class="badge-hot">{{ locale === 'zh' ? '热卖' : 'Hot' }}</span>
              </a>
            </li>
            <li>
              <a href="#">{{ locale === 'zh' ? '5代6代通用烟弹' : 'Gen 5/6 Pods' }}</a>
            </li>
            <li>
              <a href="#">{{ locale === 'zh' ? '5代6代通配烟杆' : 'Gen 5/6 Devices' }}</a>
            </li>
          </ul>

          <div class="header-actions">
            <el-select v-model="locale" @change="changeLocale" style="width: 100px">
              <el-option label="中文" value="zh" />
              <el-option label="English" value="en" />
            </el-select>
            <router-link to="/cart" class="cart-link">
              <el-badge :value="cartStore.totalQuantity" :hidden="cartStore.totalQuantity === 0">
                <el-icon :size="22"><ShoppingCart /></el-icon>
              </el-badge>
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <!-- 移动端底部导航 -->
    <nav class="mobile-nav">
      <div class="mobile-nav-item" @click="$router.push('/')">
        <span class="nav-icon">🏠</span>
        <span>{{ $t('common.home') }}</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: true }" @click="$router.push('/products')">
        <span class="nav-icon">📦</span>
        <span>{{ $t('menu.products') }}</span>
      </div>
      <div class="mobile-nav-item" @click="$router.push('/cart')">
        <span class="nav-icon">🛒</span>
        <span>{{ $t('common.cart') }}</span>
      </div>
      <div class="mobile-nav-item" @click="$router.push('/orders')">
        <span class="nav-icon">📋</span>
        <span>{{ $t('common.myOrders') }}</span>
      </div>
      <div class="mobile-nav-item" @click="handleUserClick">
        <span class="nav-icon">👤</span>
        <span>{{ userStore.isLoggedIn ? (locale === 'zh' ? '账户' : 'Account') : (locale === 'zh' ? '登录' : 'Login') }}</span>
      </div>
    </nav>

    <!-- 产品列表区域 -->
    <div class="products-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">{{ $t('menu.allProducts') }}</h2>
        </div>

        <!-- 分类筛选栏 -->
        <div class="category-tabs">
          <button
            class="category-tab"
            :class="{ active: !selectedCategory }"
            @click="selectCategory('')"
          >
            {{ $t('menu.allProducts') }}
          </button>
          <button
            v-for="cat in categoryOptions"
            :key="cat"
            class="category-tab"
            :class="{ active: selectedCategory === cat }"
            @click="selectCategory(cat)"
          >
            {{ getCategoryIcon(cat) }} {{ $t(`menu.${cat}`) }}
          </button>
        </div>

        <!-- 搜索栏 -->
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            :placeholder="$t('product.searchPlaceholder')"
            clearable
            @input="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <!-- 商品网格 -->
        <div v-loading="loading" class="product-grid">
          <div v-if="!loading && products.length === 0" class="no-data">
            <div class="no-data-icon">📦</div>
            <p>{{ $t('product.noProducts') }}</p>
          </div>
          <ProductCard
            v-for="product in products"
            :key="product.id"
            :product="product"
            @click="openProductModal(product)"
          />
        </div>

        <!-- 分页 -->
        <div v-if="totalElements > pageSize" class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="totalElements"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- Footer -->
    <footer class="footer">
      <div class="container">
        <p>© 2024 VapeShop. All rights reserved.</p>
      </div>
    </footer>

    <!-- 商品详情弹窗 -->
    <ProductModal
      :visible="modalVisible"
      :product="selectedProduct"
      :loading="modalLoading"
      @close="closeModal"
      @add-to-cart="handleModalAddToCart"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Search } from '@element-plus/icons-vue'
import { useCartStore } from '@/store/cart'
import { useUserStore } from '@/store/user'
import { productApi } from '@/api'
import ProductCard from '@/components/ProductCard.vue'
import ProductModal from '@/components/ProductModal.vue'

const { locale } = useI18n()
const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(false)
const products = ref([])
const selectedCategory = ref('')
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const totalElements = ref(0)
const modalVisible = ref(false)
const selectedProduct = ref({})
const modalLoading = ref(false)

const categoryOptions = ['pods', 'devices', 'accessories', 'ejuice']

function changeLocale(lang) {
  locale.value = lang
  localStorage.setItem('locale', lang)
}

function handleUserClick() {
  if (userStore.isLoggedIn) {
    router.push('/orders')
  } else {
    router.push('/login')
  }
}

function getCategoryIcon(category) {
  const icons = {
    pods: '🍭',
    devices: '💨',
    accessories: '⚡',
    ejuice: '🧴'
  }
  return icons[category] || '📦'
}

async function fetchProducts() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (selectedCategory.value) params.category = selectedCategory.value
    if (searchKeyword.value) params.keyword = searchKeyword.value

    const res = await productApi.getList(params)
    products.value = res.content || []
    totalElements.value = res.totalElements || products.value.length
  } catch (error) {
    console.error('Failed to fetch products:', error)
    products.value = []
  } finally {
    loading.value = false
  }
}

function selectCategory(category) {
  selectedCategory.value = category
  currentPage.value = 1
  fetchProducts()
}

let searchTimer = null
function handleSearch() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    fetchProducts()
  }, 300)
}

function handlePageChange(page) {
  currentPage.value = page
  fetchProducts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function openProductModal(product) {
  modalLoading.value = true
  modalVisible.value = true
  try {
    selectedProduct.value = await productApi.getById(product.id)
  } catch (error) {
    console.error('Failed to fetch product detail:', error)
    modalVisible.value = false
  } finally {
    modalLoading.value = false
  }
}

function closeModal() {
  modalVisible.value = false
}

function handleModalAddToCart({ product, quantity, flavor }) {
  if (!flavor) {
    ElMessage.warning(locale.value === 'zh' ? '请先选择口味！' : 'Please select a flavor first!')
    return
  }
  cartStore.addItem(product, quantity, flavor)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车' : 'Added to cart')
  closeModal()
}

function handleBuyNow({ product, quantity, flavor }) {
  if (!flavor) {
    ElMessage.warning(locale.value === 'zh' ? '请先选择口味！' : 'Please select a flavor first!')
    return
  }
  cartStore.addItem(product, quantity, flavor)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车，正在跳转...' : 'Added to cart, redirecting...')
  router.push('/checkout')
}

function handleAddToCart(product) {
  cartStore.addItem(product)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车' : 'Added to cart')
}

onMounted(() => {
  if (route.query.category) {
    selectedCategory.value = route.query.category
  }
  fetchProducts()
})
</script>

<style scoped>
.products-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 主导航栏 */
.main-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  display: flex;
  align-items: center;
  padding: 0;
}

.header-logo .brand-text {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  text-decoration: none;
}

.main-menu {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 auto;
  padding: 0;
  list-style: none;
}

.main-menu a {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 10px 16px;
  color: #333;
  text-decoration: none;
  font-weight: 500;
  font-size: 15px;
  border-radius: 6px;
  transition: all 0.2s;
}

.main-menu a:hover,
.main-menu li:hover > a {
  color: #409eff;
  background: #f5f7fa;
}

.main-menu .badge-hot {
  background: #FF0000;
  color: #fff;
  padding: 2px 6px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: normal;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-link {
  color: #666;
  font-size: 20px;
  text-decoration: none;
  position: relative;
}

.cart-link:hover {
  color: #409eff;
}

/* 产品区域 */
.products-section {
  padding: 40px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 24px;
  background: #409eff;
  border-radius: 2px;
}

/* 分类筛选栏 */
.category-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 4px;
}

.category-tabs::-webkit-scrollbar {
  display: none;
}

.category-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  white-space: nowrap;
  transition: all 0.2s;
}

.category-tab:hover {
  background: #ecf5ff;
  color: #409eff;
  border-color: #409eff;
}

.category-tab.active {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}

/* 搜索栏 */
.search-bar {
  margin-bottom: 24px;
}

.search-bar :deep(.el-input) {
  max-width: 400px;
}

/* 商品网格 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 24px;
  min-height: 400px;
}

.no-data {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 20px;
}

.no-data-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.no-data p {
  color: #999;
  font-size: 16px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

/* Footer */
.footer {
  background: #fff;
  padding: 24px 0;
  text-align: center;
  color: #999;
  margin-top: 40px;
  border-top: 1px solid #eee;
}

/* 移动端底部导航 */
.mobile-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.1);
  z-index: 998;
  padding: 8px 0;
  padding-bottom: calc(8px + env(safe-area-inset-bottom));
}

.mobile-nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 8px 4px;
  color: #999;
  text-decoration: none;
  font-size: 10px;
  cursor: pointer;
  transition: color 0.2s;
}

.mobile-nav-item.active {
  color: #409eff;
}

.mobile-nav-item .nav-icon {
  font-size: 20px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .main-menu {
    display: none;
  }

  .mobile-nav {
    display: flex;
  }

  .products-section {
    padding: 16px 0;
    padding-bottom: 80px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .category-tabs {
    padding: 0 0 8px;
  }

  .category-tab {
    padding: 8px 16px;
    font-size: 13px;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .search-bar {
    margin-bottom: 16px;
  }

  .search-bar :deep(.el-input) {
    max-width: 100%;
  }

  .footer {
    margin-bottom: 70px;
  }
}
</style>
