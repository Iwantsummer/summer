import axios from 'axios'

// 用户 API 实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 管理员 API 实例
const apiAdmin = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 用户请求拦截器
api.interceptors.request.use(config => {
  const token = localStorage.getItem('user_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 管理员请求拦截器
apiAdmin.interceptors.request.use(config => {
  const token = sessionStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 用户响应拦截器
api.interceptors.response.use(
  response => response.data.data ?? response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('user_token')
      // 避免重复跳转
      const currentPath = window.location.pathname
      if (!currentPath.startsWith('/admin') && !currentPath.startsWith('/login')) {
        window.location.href = '/login'
      }
    } else if (error.response?.status === 403) {
      // 403 权限不足，可能是 token 无效或权限不够
      const message = error.response?.data?.message
      if (message) {
        console.error('权限错误:', message)
      }
    }
    return Promise.reject(error)
  }
)

// 管理员响应拦截器
apiAdmin.interceptors.response.use(
  response => response.data.data ?? response.data,
  error => {
    if (error.response?.status === 401) {
      sessionStorage.removeItem('admin_token')
      window.location.href = '/admin/login'
    } else if (error.response?.status === 403) {
      // 403 权限不足，可能是 token 无效
      const message = error.response?.data?.message
      if (message) {
        console.error('权限错误:', message)
      }
    }
    return Promise.reject(error)
  }
)

export { api, apiAdmin }

// 认证 API（用户）
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  googleAuth: (data) => api.post('/auth/google', data),
  getMe: () => api.get('/auth/me'),
  logout: () => api.post('/auth/logout')
}

// 管理员认证 API
export const adminAuthApi = {
  login: (data) => apiAdmin.post('/admin/auth/login', data),
  getMe: () => apiAdmin.get('/admin/auth/me'),
  logout: () => apiAdmin.post('/admin/auth/logout')
}

// 商品 API
export const productApi = {
  getList: (params) => api.get('/products', { params }),
  getById: (id) => api.get(`/products/${id}`),
  getCategories: () => api.get('/categories')
}

// 购物车 API
export const cartApi = {
  getCart: () => api.get('/cart'),
  addItem: (data) => api.post('/cart', data),
  updateItem: (itemId, data) => api.put(`/cart/${itemId}`, data),
  removeItem: (itemId) => api.delete(`/cart/${itemId}`),
  clearCart: () => api.delete('/cart')
}

// 地址 API
export const addressApi = {
  getList: () => api.get('/addresses'),
  add: (data) => api.post('/addresses', data),
  update: (id, data) => api.put(`/addresses/${id}`, data),
  remove: (id) => api.delete(`/addresses/${id}`),
  setDefault: (id) => api.put(`/addresses/${id}/default`)
}

// 订单 API
export const orderApi = {
  create: (data) => api.post('/orders', data),
  getMyOrders: (params) => api.get('/orders/my', { params }),
  getById: (id) => api.get(`/orders/${id}`),
  getTracking: (id) => api.get(`/orders/${id}/tracking`)
}

// 管理端商品 API
export const adminProductApi = {
  getList: (params) => apiAdmin.get('/admin/products', { params }),
  create: (data) => apiAdmin.post('/admin/products', data),
  update: (id, data) => apiAdmin.put(`/admin/products/${id}`, data),
  toggleStatus: (id) => apiAdmin.patch(`/admin/products/${id}/status`),
  delete: (id) => apiAdmin.delete(`/admin/products/${id}`)
}

// 管理端订单 API
export const adminOrderApi = {
  getList: (params) => apiAdmin.get('/admin/orders', { params }),
  getById: (id) => apiAdmin.get(`/admin/orders/${id}`),
  updateStatus: (id, status) => apiAdmin.patch(`/admin/orders/${id}/status`, { status }),
  ship: (id, trackingNumber) => apiAdmin.patch(`/admin/orders/${id}/ship`, { trackingNumber })
}

// 支付 API
export const paymentApi = {
  create: (orderId, paymentMethod) => api.post('/payments/create', { orderId, paymentMethod }),
  createPaypalOrder: (orderId) => api.post(`/payments/paypal/create`, { orderId }),
  capturePaypalOrder: (orderId, paypalOrderId) => api.post(`/payments/paypal/capture`, { orderId, paypalOrderId }),
  createStripeIntent: (orderId) => api.post(`/payments/stripe/create-intent`, { orderId }),
  confirmStripePayment: (orderId, paymentIntentId) => api.post(`/payments/stripe/confirm`, { orderId, paymentIntentId }),
  getPaymentStatus: (orderId) => api.get(`/payments/order/${orderId}`)
}
