<template>
  <div class="register-page">
    <div class="register-card">
      <h2>{{ $t('auth.register') }}</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item :label="$t('auth.name')" prop="name">
          <el-input v-model="form.name" :placeholder="locale === 'zh' ? '请输入姓名' : 'Please enter your name'" />
        </el-form-item>
        <el-form-item :label="$t('auth.email')" prop="email">
          <el-input v-model="form.email" type="email" placeholder="email@example.com" />
        </el-form-item>
        <el-form-item :label="$t('auth.password')" prop="password">
          <el-input v-model="form.password" type="password" show-password :placeholder="locale === 'zh' ? '请输入密码' : 'Please enter password'" />
        </el-form-item>
        <el-form-item :label="$t('auth.confirmPassword')" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password :placeholder="locale === 'zh' ? '请确认密码' : 'Please confirm password'" />
        </el-form-item>
        <el-button type="primary" style="width: 100%" :loading="loading" @click="handleRegister">
          {{ $t('auth.register') }}
        </el-button>
      </el-form>
      <div class="footer-text">
        <span>{{ $t('auth.hasAccount') }}</span>
        <router-link to="/login">{{ $t('auth.loginNow') }}</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'

const { locale } = useI18n()
const router = useRouter()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  name: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 使用 computed 属性，确保 locale 变化时规则同步更新
const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error(locale.value === 'zh' ? '两次密码不一致' : 'Passwords do not match'))
  } else {
    callback()
  }
}

const rules = computed(() => ({
  name: [
    { required: true, message: locale.value === 'zh' ? '请输入姓名' : 'Please enter name' }
  ],
  email: [
    { required: true, message: locale.value === 'zh' ? '请输入邮箱' : 'Please enter email' },
    { type: 'email', message: locale.value === 'zh' ? '请输入有效邮箱' : 'Please enter valid email' }
  ],
  password: [
    { required: true, message: locale.value === 'zh' ? '请输入密码' : 'Please enter password' },
    { min: 6, message: locale.value === 'zh' ? '密码至少6位' : 'Password at least 6 characters' }
  ],
  confirmPassword: [
    { required: true, message: locale.value === 'zh' ? '请确认密码' : 'Please confirm password' },
    { validator: validateConfirm }
  ]
}))

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authApi.register({
      name: form.name,
      email: form.email,
      password: form.password
    })
    ElMessage.success(locale.value === 'zh' ? '注册成功，请登录' : 'Registration successful, please login')
    router.push('/login')
  } catch (error) {
    const message = error.response?.data?.message ||
      (locale.value === 'zh' ? '注册失败' : 'Registration failed')
    ElMessage.error(message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}

.register-card h2 {
  text-align: center;
  margin-bottom: 24px;
  color: #333;
}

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

@media (max-width: 480px) {
  .register-card {
    padding: 24px;
  }
}
</style>
