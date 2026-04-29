import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { productApi, adminProductApi } from '@/api'

export const useProductStore = defineStore('product', () => {
  // 用户端状态
  const products = ref([])
  const currentProduct = ref(null)
  const categories = ref([])
  const totalElements = ref(0)
  const totalPages = ref(0)

  // 管理端状态
  const adminProducts = ref([])

  // 加载状态
  const loading = ref(false)

  // 过滤器
  const filters = ref({
    category: '',
    keyword: '',
    page: 0,
    size: 20
  })

  // ============ 用户端 API ============

  async function fetchProducts() {
    loading.value = true
    try {
      const params = { ...filters.value }
      if (!params.category) delete params.category
      if (!params.keyword) delete params.keyword

      const res = await productApi.getList(params)
      products.value = res.content || []
      totalElements.value = res.totalElements || products.value.length
      totalPages.value = res.totalPages || 1
    } catch (error) {
      console.error('Failed to fetch products:', error)
      products.value = []
    } finally {
      loading.value = false
    }
  }

  async function fetchProductDetail(id) {
    loading.value = true
    try {
      const res = await productApi.getById(id)
      currentProduct.value = res
      return res
    } catch (error) {
      console.error('Failed to fetch product detail:', error)
      currentProduct.value = null
      throw error
    } finally {
      loading.value = false
    }
  }

  async function fetchCategories() {
    try {
      const res = await productApi.getCategories()
      categories.value = res || []
    } catch (error) {
      console.error('Failed to fetch categories:', error)
      categories.value = []
    }
  }

  // ============ 管理端 API ============

  async function fetchAdminProducts() {
    loading.value = true
    try {
      const params = { ...filters.value }
      if (!params.category) delete params.category
      if (!params.keyword) delete params.keyword

      const res = await adminProductApi.getList(params)
      adminProducts.value = res.content || []
      totalElements.value = res.totalElements || adminProducts.value.length
      totalPages.value = res.totalPages || 1
    } catch (error) {
      console.error('Failed to fetch admin products:', error)
      adminProducts.value = []
    } finally {
      loading.value = false
    }
  }

  async function createProduct(data) {
    const res = await adminProductApi.create(data)
    await fetchAdminProducts()
    return res
  }

  async function updateProduct(id, data) {
    const res = await adminProductApi.update(id, data)
    await fetchAdminProducts()
    return res
  }

  async function toggleProductStatus(id) {
    const product = adminProducts.value.find(p => p.id === id)
    if (!product) return
    await adminProductApi.toggleStatus(id, !product.isActive)
    await fetchAdminProducts()
  }

  async function deleteProduct(id) {
    await adminProductApi.delete(id)
    await fetchAdminProducts()
  }

  // ============ 过滤器操作 ============

  function setCategory(category) {
    filters.value.category = category
    filters.value.page = 0
  }

  function setKeyword(keyword) {
    filters.value.keyword = keyword
    filters.value.page = 0
  }

  function setPage(page) {
    filters.value.page = page
  }

  function resetFilters() {
    filters.value = {
      category: '',
      keyword: '',
      page: 0,
      size: 20
    }
  }

  return {
    // 状态
    products,
    currentProduct,
    categories,
    adminProducts,
    totalElements,
    totalPages,
    loading,
    filters,
    // 用户端操作
    fetchProducts,
    fetchProductDetail,
    fetchCategories,
    // 管理端操作
    fetchAdminProducts,
    createProduct,
    updateProduct,
    toggleProductStatus,
    deleteProduct,
    // 过滤器操作
    setCategory,
    setKeyword,
    setPage,
    resetFilters
  }
})
