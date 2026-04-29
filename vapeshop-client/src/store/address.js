import { defineStore } from 'pinia'
import { ref } from 'vue'
import { addressApi } from '@/api'

export const useAddressStore = defineStore('address', () => {
  const addresses = ref([])
  const loading = ref(false)
  const error = ref(null)

  async function fetchAddresses() {
    loading.value = true
    error.value = null
    try {
      addresses.value = await addressApi.getList()
    } catch (err) {
      error.value = err.message || 'Failed to fetch addresses'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function addAddress(data) {
    loading.value = true
    error.value = null
    try {
      const newAddress = await addressApi.add(data)
      addresses.value.unshift(newAddress)
      return newAddress
    } catch (err) {
      error.value = err.message || 'Failed to add address'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function updateAddress(id, data) {
    loading.value = true
    error.value = null
    try {
      const updated = await addressApi.update(id, data)
      const index = addresses.value.findIndex(a => a.id === id)
      if (index !== -1) {
        addresses.value[index] = updated
      }
      return updated
    } catch (err) {
      error.value = err.message || 'Failed to update address'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function removeAddress(id) {
    loading.value = true
    error.value = null
    try {
      await addressApi.remove(id)
      addresses.value = addresses.value.filter(a => a.id !== id)
    } catch (err) {
      error.value = err.message || 'Failed to remove address'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function setDefaultAddress(id) {
    loading.value = true
    error.value = null
    try {
      await addressApi.setDefault(id)
      addresses.value.forEach(addr => {
        addr.isDefault = addr.id === id
      })
    } catch (err) {
      error.value = err.message || 'Failed to set default address'
      throw err
    } finally {
      loading.value = false
    }
  }

  return {
    addresses,
    loading,
    error,
    fetchAddresses,
    addAddress,
    updateAddress,
    removeAddress,
    setDefaultAddress
  }
})
