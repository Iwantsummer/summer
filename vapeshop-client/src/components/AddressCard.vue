<template>
  <div class="address-card" :class="{ 'is-default': address.isDefault }">
    <div v-if="address.isDefault" class="default-badge">默认</div>
    <div class="info">
      <p class="name">{{ address.name }}</p>
      <p class="phone">{{ address.phone }}</p>
      <p class="address">
        {{ getCountryName(address.country) }} {{ address.city }}
        {{ address.district ? address.district + ' ' : '' }}{{ address.detail }}
      </p>
    </div>
    <div class="actions">
      <el-button @click="edit" text type="primary">{{ $t('common.edit') }}</el-button>
      <el-button @click="handleSetDefault" text type="success" :disabled="address.isDefault">设为默认</el-button>
      <el-button @click="remove" text type="danger" :disabled="address.isDefault">{{ $t('common.delete') }}</el-button>
    </div>
  </div>
</template>

<script setup>
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAddressStore } from '@/store/address'

const props = defineProps({
  address: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['edit'])
const addressStore = useAddressStore()

const countryNames = {
  US: '美国',
  CN: '中国',
  UK: '英国',
  CA: '加拿大',
  AU: '澳大利亚',
  JP: '日本',
  DE: '德国',
  FR: '法国'
}

function getCountryName(code) {
  return countryNames[code] || code
}

function edit() {
  emit('edit', props.address)
}

async function remove() {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await addressStore.removeAddress(props.address.id)
    ElMessage.success('删除成功')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '删除失败')
    }
  }
}

async function handleSetDefault() {
  try {
    await addressStore.setDefaultAddress(props.address.id)
    ElMessage.success('设置成功')
  } catch (err) {
    ElMessage.error(err.message || '设置失败')
  }
}
</script>

<style scoped>
.address-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  position: relative;
  border: 1px solid #ebeef5;
}

.address-card.is-default {
  border-color: #67c23a;
}

.default-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: #67c23a;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.info {
  margin-bottom: 12px;
}

.info .name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.info .phone {
  color: #606266;
  margin-bottom: 8px;
}

.info .address {
  color: #909399;
  font-size: 14px;
  line-height: 1.5;
}

.actions {
  display: flex;
  gap: 8px;
  border-top: 1px solid #ebeef5;
  padding-top: 12px;
}
</style>
