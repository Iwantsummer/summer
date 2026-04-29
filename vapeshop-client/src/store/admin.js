import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { adminAuthApi } from '@/api'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(sessionStorage.getItem('admin_token') || '')
  const admin = ref(null)
  const initialized = ref(false)

  const isLoggedIn = computed(() => !!token.value)
  const isInitialized = computed(() => initialized.value)

  async function login(username, password) {
    const res = await adminAuthApi.login({ username, password })
    token.value = res.token
    admin.value = res.admin
    sessionStorage.setItem('admin_token', res.token)
    initialized.value = true
    return res
  }

  async function fetchAdmin() {
    if (!token.value) {
      initialized.value = true
      return
    }
    try {
      const res = await adminAuthApi.getMe()
      admin.value = res
    } catch {
      logout()
    } finally {
      initialized.value = true
    }
  }

  async function logout() {
    try {
      await adminAuthApi.logout()
    } catch {
      // ignore
    }
    token.value = ''
    admin.value = null
    initialized.value = false
    sessionStorage.removeItem('admin_token')
  }

  // Initialize - 异步初始化但追踪状态
  if (token.value) {
    fetchAdmin()
  } else {
    initialized.value = true
  }

  return {
    token,
    admin,
    initialized,
    isLoggedIn,
    isInitialized,
    login,
    fetchAdmin,
    logout
  }
})
