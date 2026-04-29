<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <h2>VapeShop Admin</h2>
      <nav>
        <router-link to="/admin/products">
          <el-icon><Box /></el-icon>
          {{ $t('admin.productManagement') }}
        </router-link>
        <router-link to="/admin/orders">
          <el-icon><Document /></el-icon>
          {{ $t('admin.orderManagement') }}
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <el-button @click="handleLogout">{{ $t('common.logout') }}</el-button>
      </div>
    </aside>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { Box, Document } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const router = useRouter()

function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('isAdmin')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 240px;
  background: #304156;
  color: #fff;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.sidebar h2 {
  font-size: 18px;
  margin-bottom: 24px;
  text-align: center;
}

.sidebar nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sidebar nav a {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  color: #bfcbd9;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.2s;
}

.sidebar nav a:hover,
.sidebar nav a.router-link-active {
  background: #263445;
  color: #409eff;
}

.sidebar-footer {
  padding-top: 16px;
  border-top: 1px solid #3d4a5c;
}

.main {
  flex: 1;
  padding: 20px;
  background: #f5f7fa;
}
</style>
