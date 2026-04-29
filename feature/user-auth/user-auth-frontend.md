# 用户认证模块 - 前端开发笔记

## 概述
用户端登录/注册功能，支持账号密码和Google OAuth登录

## 运用组件

| 组件 | 说明 |
|------|------|
| Login.vue | 登录页 |
| Register.vue | 注册页 |
| Navbar.vue | 顶部导航（含用户菜单） |
| useAuth.js | 认证状态 composable |

## 页面结构

### 登录页 (Login.vue)
```
├── Logo
├── 邮箱输入框
├── 密码输入框
├── 登录按钮
├── Google 登录按钮
└── 注册链接
```

### 注册页 (Register.vue)
```
├── Logo
├── 姓名输入框
├── 邮箱输入框
├── 密码输入框
├── 确认密码输入框
├── 注册按钮
└── 登录链接
```

## 对接第三方：Google OAuth

### 流程
```
1. 用户点击 "Google 登录"
2. 跳转 Google 授权页面
3. 用户授权后，Google 返回 code
4. 前端将 code 发送到后端 /api/auth/google
5. 后端兑换 token 并返回 JWT
6. 前端存储 token，跳转首页
```

### 关键代码
```javascript
// Google 登录
const loginWithGoogle = () => {
  // 方式1: 后端重定向方式
  window.location.href = `${API_BASE}/api/auth/google`

  // 方式2: Google SDK 方式
  google.accounts.id.initialize({
    client_id: 'YOUR_CLIENT_ID',
    callback: handleGoogleResponse
  })
  google.accounts.id.prompt()
}

const handleGoogleResponse = (response) => {
  // 发送 token 到后端验证
  axios.post('/api/auth/google', { token: response.credential })
}
```

## 认证状态管理

### useAuth composable
```javascript
// stores/auth.js
{
  user: { id, name, email, avatar } | null,
  isLoggedIn: boolean,
  token: string | null
}

// Actions
login(credentials)      // 账号密码登录
loginWithGoogle(token) // Google 登录
register(data)         // 注册
logout()               // 登出
fetchUser()            // 获取当前用户
```

## 路由守卫
```javascript
// router/index.js
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('user_token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})
```

## 状态
- [ ] 待开发
