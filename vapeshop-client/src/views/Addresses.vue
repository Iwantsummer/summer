<template>
  <div class="addresses-page">
    <header class="header">
      <div class="container">
        <div class="header-content">
          <span class="back-btn" @click="$router.back()">&lt;</span>
          <h1>{{ $t('address.title') }}</h1>
          <div></div>
        </div>
      </div>
    </header>

    <div class="container">
      <div v-if="addressStore.loading" class="loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        {{ $t('common.loading') }}
      </div>

      <div v-else-if="addressStore.addresses.length === 0" class="empty-state">
        <el-empty :description="$t('address.emptyAddress')">
          <el-button type="primary" @click="goToEdit(null)">{{ $t('address.addAddress') }}</el-button>
        </el-empty>
      </div>

      <div v-else class="address-list">
        <AddressCard
          v-for="address in addressStore.addresses"
          :key="address.id"
          :address="address"
          @edit="goToEdit"
        />
      </div>

      <el-button
        v-if="addressStore.addresses.length > 0"
        type="primary"
        size="large"
        class="add-btn"
        @click="goToEdit(null)"
      >
        {{ $t('address.addAddress') }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'
import { useAddressStore } from '@/store/address'
import AddressCard from '@/components/AddressCard.vue'

const router = useRouter()
const addressStore = useAddressStore()

onMounted(async () => {
  await addressStore.fetchAddresses()
})

function goToEdit(address) {
  if (address) {
    router.push(`/address/edit/${address.id}`)
  } else {
    router.push('/address/edit')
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

.loading {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.empty-state {
  padding: 60px 0;
  text-align: center;
}

.address-list {
  padding-bottom: 80px;
}

.add-btn {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 40px);
  max-width: 760px;
}
</style>
