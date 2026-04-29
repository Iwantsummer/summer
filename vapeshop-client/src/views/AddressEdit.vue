<template>
  <div class="address-edit-page">
    <header class="header">
      <div class="container">
        <div class="header-content">
          <span class="back-btn" @click="$router.back()">&lt;</span>
          <h1>{{ isEdit ? $t('address.editAddress') : $t('address.addAddress') }}</h1>
          <div></div>
        </div>
      </div>
    </header>

    <div class="container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="address-form"
      >
        <el-form-item :label="$t('address.receiverName')" prop="name">
          <el-input v-model="form.name" :placeholder="$t('address.receiverNamePlaceholder')" />
        </el-form-item>

        <el-form-item :label="$t('address.phone')" prop="phone">
          <el-input v-model="form.phone" :placeholder="$t('address.phonePlaceholder')" />
        </el-form-item>

        <el-form-item :label="$t('address.country')" prop="country">
          <el-select v-model="form.country" :placeholder="$t('address.selectCountry')" style="width: 100%">
            <el-option label="美国 (US)" value="US" />
            <el-option label="中国 (CN)" value="CN" />
            <el-option label="英国 (UK)" value="UK" />
            <el-option label="加拿大 (CA)" value="CA" />
            <el-option label="澳大利亚 (AU)" value="AU" />
            <el-option label="日本 (JP)" value="JP" />
            <el-option label="德国 (DE)" value="DE" />
            <el-option label="法国 (FR)" value="FR" />
          </el-select>
        </el-form-item>

        <el-form-item :label="$t('address.city')" prop="city">
          <el-input v-model="form.city" :placeholder="$t('address.cityPlaceholder')" />
        </el-form-item>

        <el-form-item :label="$t('address.district')" prop="district">
          <el-input v-model="form.district" :placeholder="$t('address.districtPlaceholder')" />
        </el-form-item>

        <el-form-item :label="$t('address.detailAddress')" prop="detail">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="3"
            :placeholder="$t('address.detailPlaceholder')"
          />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="form.isDefault">{{ $t('address.setAsDefault') }}</el-checkbox>
        </el-form-item>

        <div class="form-actions">
          <el-button @click="$router.back()">{{ $t('common.cancel') }}</el-button>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ $t('common.save') }}
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAddressStore } from '@/store/address'

const route = useRoute()
const router = useRouter()
const addressStore = useAddressStore()
const formRef = ref(null)
const loading = ref(false)

const isEdit = computed(() => !!route.params.id)
const addressId = computed(() => route.params.id ? parseInt(route.params.id) : null)

const form = reactive({
  name: '',
  phone: '',
  country: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

const rules = {
  name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话号码', trigger: 'blur' }],
  country: [{ required: true, message: '请选择国家', trigger: 'change' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

onMounted(async () => {
  if (isEdit.value) {
    await addressStore.fetchAddresses()
    const address = addressStore.addresses.find(a => a.id === addressId.value)
    if (address) {
      form.name = address.name
      form.phone = address.phone
      form.country = address.country
      form.city = address.city
      form.district = address.district || ''
      form.detail = address.detail
      form.isDefault = address.isDefault
    } else {
      ElMessage.error('地址不存在')
      router.back()
    }
  }
})

async function handleSubmit() {
  try {
    await formRef.value.validate()
    loading.value = true

    const data = {
      name: form.name,
      phone: form.phone,
      country: form.country,
      city: form.city,
      district: form.district || undefined,
      detail: form.detail,
      isDefault: form.isDefault
    }

    if (isEdit.value) {
      await addressStore.updateAddress(addressId.value, data)
      ElMessage.success('更新成功')
    } else {
      await addressStore.addAddress(data)
      ElMessage.success('添加成功')
    }
    router.back()
  } catch (err) {
    if (err !== false) {
      ElMessage.error(err.message || '保存失败')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  padding: 16px 0;
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-btn {
  font-size: 24px;
  cursor: pointer;
  width: 40px;
}

.header h1 {
  font-size: 18px;
  margin: 0;
}

.address-form {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

.form-actions .el-button {
  flex: 1;
}
</style>
