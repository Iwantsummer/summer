# 地址管理模块 - 前端开发笔记

## 概述
收货地址列表、新增、编辑、删除、设置默认

## 页面结构

### 地址列表页 (Addresses.vue)
```
├── 顶部导航（返回、标题 "收货地址"）
├── 地址卡片列表
│   └── AddressCard × N
│       ├── 收货人姓名
│       ├── 电话
│       ├── 收货地址（国家+城市+详细地址）
│       ├── 默认标签（默认地址显示）
│       ├── 编辑按钮
│       └── 删除按钮
├── 新增地址按钮
├── 空状态提示（无地址时）
└── 底部导航（移动端）
```

### 地址编辑页 (AddressEdit.vue)
```
├── 顶部导航（返回、标题 "新增/编辑地址"）
├── 表单
│   ├── 收货人姓名输入框
│   ├── 电话输入框
│   ├── 国家选择框
│   ├── 城市输入框
│   ├── 区县输入框（可选）
│   ├── 详细地址输入框
│   └── 设为默认地址复选框
├── 保存按钮
└── 取消按钮
```

## 运用组件

| 组件 | 说明 |
|------|------|
| Addresses.vue | 地址列表页 |
| AddressEdit.vue | 地址编辑页（新增/编辑） |
| AddressCard.vue | 地址卡片组件 |
| Navbar.vue | 顶部导航 |
| MobileNav.vue | 移动端底部标签栏 |

## 组件设计

### AddressCard.vue
```vue
<template>
  <div class="address-card" :class="{ 'is-default': address.isDefault }">
    <div class="default-badge" v-if="address.isDefault">默认</div>
    <div class="info">
      <p class="name">{{ address.name }}</p>
      <p class="phone">{{ address.phone }}</p>
      <p class="address">
        {{ address.country }} {{ address.city }}
        {{ address.district }} {{ address.detail }}
      </p>
    </div>
    <div class="actions">
      <button @click="edit">编辑</button>
      <button @click="remove" v-if="!address.isDefault">删除</button>
    </div>
  </div>
</template>
```

### AddressEdit.vue 表单字段
```vue
<template>
  <form @submit.prevent="save">
    <input v-model="form.name" placeholder="收货人姓名" required />
    <input v-model="form.phone" placeholder="电话" required />

    <select v-model="form.country" required>
      <option value="">选择国家</option>
      <option value="US">美国</option>
      <option value="CN">中国</option>
      <option value="UK">英国</option>
      <!-- 更多国家 -->
    </select>

    <input v-model="form.city" placeholder="城市" required />
    <input v-model="form.district" placeholder="区县（可选）" />
    <textarea v-model="form.detail" placeholder="详细地址" required></textarea>

    <label>
      <input type="checkbox" v-model="form.isDefault" />
      设为默认地址
    </label>

    <button type="submit">保存</button>
  </form>
</template>
```

## 状态管理

### address store
```javascript
// stores/address.js
{
  addresses: [
    { id, name, phone, country, city, district, detail, isDefault }
  ]
}

// Actions
fetchAddresses()      // 获取地址列表
addAddress(data)       // 新增地址
updateAddress(id, data) // 更新地址
deleteAddress(id)     // 删除地址
setDefault(id)        // 设置默认地址
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/addresses | 地址列表 |
| POST | /api/addresses | 新增地址 |
| PUT | /api/addresses/{id} | 更新地址 |
| DELETE | /api/addresses/{id} | 删除地址 |
| PUT | /api/addresses/{id}/default | 设置默认 |

## 状态
- [ ] 待开发
