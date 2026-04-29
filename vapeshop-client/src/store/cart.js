import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart') || '[]'))

  const totalQuantity = computed(() =>
    items.value.reduce((sum, item) => sum + item.quantity, 0)
  )

  const totalAmount = computed(() =>
    items.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
  )

  function addItem(product, quantity = 1, flavor = null) {
    const existing = items.value.find(i => i.id === product.id && (i.flavor || 'default') === (flavor || 'default'))
    if (existing) {
      existing.quantity += quantity
    } else {
      items.value.push({ id: product.id, name: product.name, price: product.price, imageUrl: product.imageUrl, stock: product.stock, flavor, quantity })
    }
    saveCart()
  }

  function removeItem(id, flavor) {
    const key = `${id}__${flavor || 'default'}`
    const index = items.value.findIndex(i => `${i.id}__${i.flavor || 'default'}` === key)
    if (index !== -1) {
      items.value.splice(index, 1)
      saveCart()
    }
  }

  function updateQuantity(id, flavor, quantity) {
    const key = `${id}__${flavor || 'default'}`
    const item = items.value.find(i => `${i.id}__${i.flavor || 'default'}` === key)
    if (item) {
      item.quantity = quantity
      saveCart()
    }
  }

  function clearCart() {
    items.value = []
    saveCart()
  }

  function saveCart() {
    localStorage.setItem('cart', JSON.stringify(items.value))
  }

  return {
    items,
    totalQuantity,
    totalAmount,
    addItem,
    removeItem,
    updateQuantity,
    clearCart
  }
})
