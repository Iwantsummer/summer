<template>
  <div class="login-page">
    <div class="login-card">
      <h2>{{ $t('auth.login') }}</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item :label="$t('auth.email')" prop="email">
          <el-input v-model="form.email" type="email" placeholder="email@example.com" />
        </el-form-item>
        <el-form-item :label="$t('auth.password')" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-button type="primary" style="width: 100%" :loading="loading" @click="handleLogin">
          {{ $t('auth.loginWithEmail') }}
        </el-button>
        <div class="divider">
          <span>{{ locale === 'zh' ? '或' : 'OR' }}</span>
        </div>
        <el-button style="width: 100%" @click="handleGoogleLogin" :loading="googleLoading">
          <svg class="google-icon" viewBox="0 0 24 24" width="18" height="18">
            <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
            <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
            <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/>
            <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
          </svg>
          {{ $t('auth.loginWithGoogle') }}
        </el-button>
      </el-form>
      <div class="footer-text">
        <span>{{ $t('auth.noAccount') }}</span>
        <router-link to="/register">{{ $t('auth.registerNow') }}</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const { locale } = useI18n()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const googleLoading = ref(false)
const googleReady = ref(false)

const form = reactive({
  email: '',
  password: ''
})

// 使用 computed 属性，确保 locale 变化时规则同步更新
const rules = computed(() => ({
  email: [
    { required: true, message: locale.value === 'zh' ? '请输入邮箱' : 'Please enter email' },
    { type: 'email', message: locale.value === 'zh' ? '请输入有效邮箱' : 'Please enter valid email' }
  ],
  password: [
    { required: true, message: locale.value === 'zh' ? '请输入密码' : 'Please enter password' },
    { min: 6, message: locale.value === 'zh' ? '密码至少6位' : 'Password at least 6 characters' }
  ]
}))

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form.email, form.password)
    ElMessage.success(locale.value === 'zh' ? '登录成功' : 'Login successful')
    router.push('/')
  } catch (error) {
    const message = error.response?.data?.message ||
      (locale.value === 'zh' ? '登录失败' : 'Login failed')
    ElMessage.error(message)
  } finally {
    loading.value = false
  }
}

// Google SDK 加载 Promise
function loadGoogleSDK() {
  return new Promise((resolve, reject) => {
    if (typeof google !== 'undefined' && typeof google.accounts !== 'undefined') {
      resolve()
      return
    }

    const script = document.createElement('script')
    script.src = 'https://accounts.google.com/gsi/client'
    script.async = true
    script.defer = true
    script.onload = () => {
      // 等待 Google SDK 完全加载
      const checkGoogle = setInterval(() => {
        if (typeof google !== 'undefined' && typeof google.accounts !== 'undefined') {
          clearInterval(checkGoogle)
          resolve()
        }
      }, 50)
      // 超时 10 秒
      setTimeout(() => {
        clearInterval(checkGoogle)
        reject(new Error('Google SDK load timeout'))
      }, 10000)
    }
    script.onerror = () => reject(new Error('Failed to load Google SDK'))
    document.head.appendChild(script)
  })
}

async function handleGoogleLogin() {
  googleLoading.value = true

  try {
    // 确保 Google SDK 已加载
    if (!googleReady.value) {
      await loadGoogleSDK()
      googleReady.value = true
    }

    // 配置 Google OAuth - 使用 id_token 而非 access_token
    const client = google.accounts.oauth2.initTokenClient({
      client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID || '',
      scope: 'email profile openid',
      callback: async (response) => {
        if (response.error) {
          ElMessage.error(response.error)
          googleLoading.value = false
          return
        }

        // response 包含 id_token（Google JWT），直接发送到后端验证
        // 后端会验证 id_token 的签名，确保真实性
        try {
          await userStore.googleAuth(response.id_token, null)
          ElMessage.success(locale.value === 'zh' ? '登录成功' : 'Login successful')
          router.push('/')
        } catch (err) {
          ElMessage.error(locale.value === 'zh' ? 'Google 登录失败' : 'Google login failed')
        } finally {
          googleLoading.value = false
        }
      }
    })

    client.requestAccessToken()
  } catch (error) {
    ElMessage.error(locale.value === 'zh' ? 'Google 登录加载失败' : 'Google login failed to load')
    googleLoading.value = false
  }
}

// 页面加载时预加载 Google SDK
onMounted(() => {
  loadGoogleSDK().then(() => {
    googleReady.value = true
  }).catch(() => {
    // 静默失败，用户点击登录时再尝试加载
  })
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}

.login-card h2 {
  text-align: center;
  margin-bottom: 24px;
  color: #333;
}

.divider {
  text-align: center;
  margin: 20px 0;
  color: #999;
  position: relative;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 35%;
  height: 1px;
  background: #ddd;
}

.divider::before { left: 0; }
.divider::after { right: 0; }

.footer-text {
  margin-top: 20px;
  text-align: center;
  color: #666;
}

.footer-text a {
  color: #409eff;
  text-decoration: none;
  margin-left: 4px;
}

.google-icon {
  margin-right: 8px;
}

@media (max-width: 480px) {
  .login-card {
    padding: 24px;
  }
}
</style>
