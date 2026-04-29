<template>
  <div class="home-page">
    <!-- 主导航栏 -->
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
            <li>
              <a href="#">{{ locale === 'zh' ? '积木系列' : 'Block Series' }}</a>
            </li>
            <li>
              <a href="#">{{ locale === 'zh' ? '特价优惠' : 'Sale' }}</a>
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
            <el-dropdown trigger="click" @command="handleUserCommand">
              <div class="user-dropdown">
                <span class="user-name">{{ userStore.isLoggedIn ? userStore.user?.name || userStore.user?.email : (locale === 'zh' ? '登录' : 'Login') }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu v-if="userStore.isLoggedIn">
                  <el-dropdown-item command="orders">{{ $t('common.myOrders') }}</el-dropdown-item>
                  <el-dropdown-item command="addresses">{{ $t('address.title') }}</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>{{ $t('common.logout') }}</el-dropdown-item>
                </el-dropdown-menu>
                <el-dropdown-menu v-else>
                  <el-dropdown-item command="login">{{ $t('common.login') }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
    </header>

    <!-- 移动端底部导航 -->
    <nav class="mobile-nav">
      <div class="mobile-nav-item" :class="{ active: true }" @click="$router.push('/')">
        <span class="nav-icon">🏠</span>
        <span>{{ $t('common.home') }}</span>
      </div>
      <div class="mobile-nav-item" @click="$router.push('/products')">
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
      <el-dropdown trigger="click" @command="handleUserCommand" placement="top">
        <div class="mobile-nav-item user-nav-item">
          <span class="nav-icon">👤</span>
          <span>{{ userStore.isLoggedIn ? (locale === 'zh' ? '账户' : 'Account') : (locale === 'zh' ? '登录' : 'Login') }}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu v-if="userStore.isLoggedIn">
            <el-dropdown-item command="orders">{{ $t('common.myOrders') }}</el-dropdown-item>
            <el-dropdown-item command="addresses">{{ $t('address.title') }}</el-dropdown-item>
            <el-dropdown-item command="logout" divided>{{ $t('common.logout') }}</el-dropdown-item>
          </el-dropdown-menu>
          <el-dropdown-menu v-else>
            <el-dropdown-item command="login">{{ $t('common.login') }}</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </nav>

    <!-- Hero 区域 -->
    <section class="hero">
      <div class="container">
        <h1>{{ locale === 'zh' ? '探索电子烟产品' : 'Explore Vaping Products' }}</h1>
        <p>{{ locale === 'zh' ? '为各种风格的用户提供优质的电子烟产品' : 'Premium vaping products for every style' }}</p>
        <button class="hero-btn" @click="$router.push('/products')">
          {{ locale === 'zh' ? '立即选购' : 'Shop Now' }}
        </button>
      </div>
    </section>

    <!-- 分类区域 -->
    <section class="categories">
      <div class="container">
        <h2>{{ $t('menu.categories') }}</h2>
        <div class="category-grid">
          <router-link to="/products?category=pods" class="category-card">
            <div class="icon">🍭</div>
            <h3>{{ $t('menu.pods') }} <span class="badge-hot">{{ locale === 'zh' ? '热卖' : 'Hot' }}</span></h3>
            <p>{{ locale === 'zh' ? '一次性雾化器' : 'Disposable Devices' }}</p>
          </router-link>
          <router-link to="/products?category=devices" class="category-card">
            <div class="icon">💨</div>
            <h3>{{ $t('menu.devices') }}</h3>
            <p>{{ locale === 'zh' ? '设备主体' : 'Device Kits' }}</p>
          </router-link>
          <router-link to="/products?category=accessories" class="category-card">
            <div class="icon">⚡</div>
            <h3>{{ $t('menu.accessories') }}</h3>
            <p>{{ locale === 'zh' ? '配件充电器' : 'Chargers & Accessories' }}</p>
          </router-link>
          <router-link to="/products?category=ejuice" class="category-card">
            <div class="icon">🧴</div>
            <h3>{{ $t('menu.ejuice') }}</h3>
            <p>{{ locale === 'zh' ? '烟油系列' : 'E-Liquid Collection' }}</p>
          </router-link>
        </div>
      </div>
    </section>

    <!-- 热门商品 -->
    <section class="products-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">{{ locale === 'zh' ? '热门商品' : 'Hot Products' }}</h2>
        </div>
        <div class="product-grid">
          <ProductCard
            v-for="product in hotProducts"
            :key="product.id"
            :product="product"
            @click="openProductModal(product)"
          />
        </div>
      </div>
    </section>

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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { useCartStore } from '@/store/cart'
import { productApi } from '@/api'
import ProductCard from '@/components/ProductCard.vue'
import ProductModal from '@/components/ProductModal.vue'

const { locale } = useI18n()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const hotProducts = ref([])
const modalVisible = ref(false)
const selectedProduct = ref({})
const modalLoading = ref(false)

function changeLocale(lang) {
  locale.value = lang
  localStorage.setItem('locale', lang)
}

function handleUserClick() {
  if (userStore.isLoggedIn) {
    // 已登录，显示菜单（由 dropdown 处理）
  } else {
    router.push('/login')
  }
}

function toggleUserMenu() {
  // 由 dropdown 自动处理
}

function handleUserCommand(command) {
  switch (command) {
    case 'orders':
      router.push('/orders')
      break
    case 'addresses':
      router.push('/addresses')
      break
    case 'logout':
      userStore.logout()
      router.push('/')
      break
    case 'login':
      router.push('/login')
      break
  }
}

async function openProductModal(product) {
  modalLoading.value = true
  modalVisible.value = true
  try {
    selectedProduct.value = await productApi.getById(product.id)
  } catch (error) {
    console.error('Failed to fetch product detail:', error)
    ElMessage.error(locale.value === 'zh' ? '获取商品详情失败' : 'Failed to load product details')
    modalVisible.value = false
  } finally {
    modalLoading.value = false
  }
}

function closeModal() {
  modalVisible.value = false
}

function handleAddToCart(product) {
  cartStore.addItem(product, 1)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车' : 'Added to cart')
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
  // 只有产品有flavors时才验证口味选择
  if (product.flavors && product.flavors.length > 0 && !flavor) {
    ElMessage.warning(locale.value === 'zh' ? '请先选择口味！' : 'Please select a flavor first!')
    return
  }
  cartStore.addItem(product, quantity, flavor)
  ElMessage.success(locale.value === 'zh' ? '已加入购物车，正在跳转...' : 'Added to cart, redirecting...')
  router.push('/checkout')
}

async function fetchHotProducts() {
  try {
    const res = await productApi.getList({ size: 10 })
    hotProducts.value = (res.content || []).slice(0, 8)
  } catch (error) {
    console.error('Failed to fetch products:', error)
  }
}

onMounted(fetchHotProducts)
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 主导航栏 */
.main-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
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

.main-menu li {
  position: relative;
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

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 4px;
  color: #666;
}

.user-dropdown:hover {
  background: #f5f7fa;
  color: #409eff;
}

.user-name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-menu-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  cursor: pointer;
}

/* Hero 区域 */
.hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 80px 0;
  text-align: center;
}

.hero h1 {
  font-size: 48px;
  margin-bottom: 16px;
}

.hero p {
  font-size: 20px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.hero-btn {
  background: #fff;
  color: #667eea;
  border: none;
  padding: 16px 40px;
  font-size: 18px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.hero-btn:hover {
  background: #f5f5f5;
  transform: translateY(-2px);
}

/* 分类区域 */
.categories {
  padding: 60px 0;
}

.categories h2 {
  text-align: center;
  margin-bottom: 40px;
  font-size: 28px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.category-card {
  background: #fff;
  border-radius: 12px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  text-decoration: none;
  color: #333;
}

.category-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.15);
  color: #409eff;
}

.category-card .icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.category-card h3 {
  font-size: 20px;
  margin-bottom: 8px;
}

.category-card p {
  color: #999;
  font-size: 14px;
}

.category-card .badge-hot {
  background: #FF0000;
  color: #fff;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  margin-left: 8px;
}

/* 产品区域 */
.products-section {
  padding: 40px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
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

.product-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 24px;
}

/* Footer */
.footer {
  background: #fff;
  padding: 24px 0;
  text-align: center;
  color: #999;
  margin-top: 60px;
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

:deep(.el-dropdown) {
  flex: 1;
}

:deep(.el-dropdown-menu) {
  margin: 0;
}

:deep(.user-nav-item) {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 8px 4px;
  color: #999;
  font-size: 10px;
  cursor: pointer;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .main-menu {
    display: none;
  }

  .mobile-nav {
    display: flex;
  }

  .hero {
    padding: 120px 20px 40px;
  }

  .hero h1 {
    font-size: 28px;
  }

  .hero p {
    font-size: 14px;
  }

  .hero-btn {
    padding: 12px 24px;
    font-size: 14px;
  }

  .category-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .category-card {
    padding: 20px 12px;
  }

  .category-card .icon {
    font-size: 40px;
  }

  .category-card h3 {
    font-size: 14px;
  }

  .category-card p {
    font-size: 11px;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .products-section {
    padding: 16px 0;
  }

  .footer {
    margin-bottom: 70px;
  }
}
</style>
