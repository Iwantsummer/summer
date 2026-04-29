<template>
  <div class="admin-login">
    <div class="login-card">
      <h2>{{ $t('admin.login') }}</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item :label="$t('admin.username')" prop="username">
          <el-input v-model="form.username" :placeholder="locale === 'zh' ? '请输入用户名' : 'Please enter username'" />
        </el-form-item>
        <el-form-item :label="$t('auth.password')" prop="password">
          <el-input v-model="form.password" type="password" show-password :placeholder="locale === 'zh' ? '请输入密码' : 'Please enter password'" />
        </el-form-item>
        <el-button type="primary" style="width: 100%" :loading="loading" @click="handleLogin">
          {{ $t('auth.login') }}
        </el-button>
      </el-form>
      <div class="back-link">
        <router-link to="/">
          {{ locale === 'zh' ? '返回首页' : 'Back to Home' }}
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { useAdminStore } from '@/store/admin'
import { ElMessage } from 'element-plus'

const { locale } = useI18n()
const router = useRouter()
const adminStore = useAdminStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: locale.value === 'zh' ? '请输入用户名' : 'Please enter username' }
  ],
  password: [
    { required: true, message: locale.value === 'zh' ? '请输入密码' : 'Please enter password' }
  ]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await adminStore.login(form.username, form.password)
    ElMessage.success(locale.value === 'zh' ? '登录成功' : 'Login successful')
    router.push('/admin/products')
  } catch (error) {
    const message = error.response?.data?.message ||
      (locale.value === 'zh' ? '登录失败' : 'Login failed')
    ElMessage.error(message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #304156 0%, #1a252f 100%);
  padding: 20px;
}

.login-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}

.login-card h2 {
  text-align: center;
  margin-bottom: 24px;
  color: #333;
}

.back-link {
  margin-top: 20px;
  text-align: center;
}

.back-link a {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}

@media (max-width: 480px) {
  .login-card {
    padding: 24px;
  }
}
</style>
