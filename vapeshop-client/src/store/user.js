import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('user_token') || '')
  const user = ref(null)
  const initialized = ref(false)

  const isLoggedIn = computed(() => !!token.value)
  const isInitialized = computed(() => initialized.value)

  async function login(email, password) {
    const res = await authApi.login({ email, password })
    token.value = res.token
    user.value = res.user
    localStorage.setItem('user_token', res.token)
    initialized.value = true
    return res
  }

  async function register(email, password, name) {
    return await authApi.register({ email, password, name })
  }

  async function googleAuth(idToken, name) {
    const res = await authApi.googleAuth({ idToken, name })
    token.value = res.token
    user.value = res.user
    localStorage.setItem('user_token', res.token)
    initialized.value = true
    return res
  }

  async function fetchUser() {
    if (!token.value) {
      initialized.value = true
      return
    }
    try {
      const res = await authApi.getMe()
      user.value = res
    } catch {
      logout()
    } finally {
      initialized.value = true
    }
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch {
      // ignore
    }
    token.value = ''
    user.value = null
    initialized.value = false
    localStorage.removeItem('user_token')
  }

  // Initialize - 异步初始化但追踪状态
  if (token.value) {
    fetchUser()
  } else {
    initialized.value = true
  }

  return {
    token,
    user,
    initialized,
    isLoggedIn,
    isInitialized,
    login,
    register,
    googleAuth,
    fetchUser,
    logout
  }
})
