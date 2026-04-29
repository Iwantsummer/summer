import { createRouter, createWebHistory } from 'vue-router'
import { useAdminStore } from '@/store/admin'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('../views/Products.vue')
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/Cart.vue')
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../views/Orders.vue')
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('../views/Checkout.vue')
  },
  {
    path: '/payment/result',
    name: 'PaymentResult',
    component: () => import('../views/PaymentResult.vue')
  },
  {
    path: '/addresses',
    name: 'Addresses',
    component: () => import('../views/Addresses.vue')
  },
  {
    path: '/address/edit',
    name: 'AddressAdd',
    component: () => import('../views/AddressEdit.vue')
  },
  {
    path: '/address/edit/:id',
    name: 'AddressEdit',
    component: () => import('../views/AddressEdit.vue')
  },
  // 管理端路由
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('../views/admin/Login.vue')
  },
  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    meta: { requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/products'
      },
      {
        path: 'products',
        name: 'AdminProducts',
        component: () => import('../views/admin/Products.vue')
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('../views/admin/Orders.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 导航守卫
router.beforeEach((to, from, next) => {
  // 管理端路由守卫
  if (to.matched.some(record => record.meta.requiresAdmin)) {
    const adminStore = useAdminStore()
    if (!adminStore.isLoggedIn) {
      next('/admin/login')
      return
    }
  }

  // 访客路由守卫（已登录用户不能访问 login/register）
  if (to.matched.some(record => record.meta.guestOnly)) {
    const userStore = useUserStore()
    if (userStore.isLoggedIn) {
      next('/')
      return
    }
  }

  next()
})

export default router
