<template>
  <div class="admin-products">
    <div class="header">
      <h2>{{ $t('admin.productManagement') }}</h2>
      <el-button type="primary" @click="showDialog()">{{ $t('admin.addProduct') }}</el-button>
    </div>

    <div class="filter-bar">
      <el-input v-model="searchKeyword" :placeholder="$t('common.search')" clearable style="width: 200px" @change="fetchProducts">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="filterCategory" :placeholder="$t('admin.productCategory')" clearable style="width: 150px" @change="fetchProducts">
        <el-option v-for="cat in categories" :key="cat" :label="$t(`menu.${cat}`)" :value="cat" />
      </el-select>
      <el-select v-model="filterStatus" style="width: 120px" @change="fetchProducts">
        <el-option label="上架商品" value="active" />
        <el-option label="下架商品" value="inactive" />
        <el-option label="全部" value="all" />
      </el-select>
    </div>

    <el-table v-loading="loading" :data="products" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column :label="$t('admin.productImage')" width="100">
        <template #default="{ row }">
          <el-image :src="row.imageUrl" fit="cover" style="width: 60px; height: 60px">
            <template #error><div class="img-placeholder">-</div></template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="name" :label="$t('admin.productName')" />
      <el-table-column :label="$t('admin.productCategory')">
        <template #default="{ row }">{{ $t(`menu.${row.category}`) }}</template>
      </el-table-column>
      <el-table-column prop="price" :label="$t('admin.productPrice')">
        <template #default="{ row }">${{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" :label="$t('admin.productStock')" />
      <el-table-column :label="$t('admin.active')" width="100">
        <template #default="{ row }">
          <el-tag :type="row.isActive ? 'success' : 'danger'">
            {{ row.isActive ? $t('admin.active') : $t('admin.inactive') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="$t('common.actions')" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="showDialog(row)">{{ $t('common.edit') }}</el-button>
          <el-button size="small" type="primary" @click="toggleStatus(row)">
            {{ row.isActive ? $t('admin.inactive') : $t('admin.active') }}
          </el-button>
          <el-button size="small" type="danger" :disabled="row.isActive" @click="deleteProduct(row)">
            {{ $t('common.delete') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? $t('admin.editProduct') : $t('admin.addProduct')" width="650px">
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item :label="$t('admin.productName')" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="form.brand" placeholder="如: 悦刻, 雪加" />
        </el-form-item>
        <el-form-item :label="$t('admin.productCategory')" prop="category">
          <el-select v-model="form.category" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat" :label="$t(`menu.${cat}`)" :value="cat" />
          </el-select>
        </el-form-item>
        <div style="display: flex; gap: 12px;">
          <el-form-item :label="$t('admin.productPrice')" prop="price" style="flex: 1;">
            <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="原价" style="flex: 1;">
            <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" placeholder="划线价格" />
          </el-form-item>
        </div>
        <el-form-item :label="$t('admin.productStock')" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="$t('admin.productImage')" prop="imageUrl">
          <el-input v-model="form.imageUrl" placeholder="主图URL" />
        </el-form-item>
        <el-form-item label="口味列表">
          <el-select v-model="form.flavors" multiple placeholder="选择口味" style="width: 100%">
            <el-option v-for="flavor in flavorOptions" :key="flavor" :label="flavor" :value="flavor" />
          </el-select>
        </el-form-item>

        <!-- 规格参数 -->
        <el-form-item label="规格参数">
          <div class="specs-grid">
            <div class="spec-row">
              <span class="spec-name">尼古丁</span>
              <el-input v-model="form.specs.nicotine" placeholder="如：5% (50mg)" style="flex: 1;" />
            </div>
            <div class="spec-row">
              <span class="spec-name">烟油容量</span>
              <el-input v-model="form.specs.capacity" placeholder="如：10ml" style="flex: 1;" />
            </div>
            <div class="spec-row">
              <span class="spec-name">口数</span>
              <el-input v-model="form.specs.puffs" placeholder="如：5000口" style="flex: 1;" />
            </div>
            <div class="spec-row">
              <span class="spec-name">电池容量</span>
              <el-input v-model="form.specs.battery" placeholder="如：1400mAh" style="flex: 1;" />
            </div>
            <div class="spec-row" v-for="(spec, index) in form.customSpecs" :key="index">
              <el-input v-model="spec.key" placeholder="规格名" style="width: 40%;" />
              <el-input v-model="spec.value" placeholder="规格值" style="width: 50%;" />
              <el-button type="danger" link @click="removeCustomSpec(index)">删除</el-button>
            </div>
            <el-button type="primary" link @click="addCustomSpec">+ 添加规格</el-button>
          </div>
        </el-form-item>

        <el-form-item :label="$t('admin.productDesc')" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="简短描述" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.detailDescription" type="textarea" :rows="4" placeholder="详细产品描述，在商品详情页底部显示" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSave">{{ $t('common.save') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminProductApi } from '@/api'

const loading = ref(false)
const products = ref([])
const searchKeyword = ref('')
const filterCategory = ref('')
const filterStatus = ref('active')
const categories = ['pods', 'devices', 'accessories', 'ejuice']

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  name: '',
  brand: '',
  category: 'pods',
  price: 0,
  originalPrice: null,
  stock: 0,
  imageUrl: '',
  description: '',
  detailDescription: '',
  flavors: [],
  specs: {
    nicotine: '',
    capacity: '',
    puffs: '',
    battery: ''
  },
  customSpecs: []
})

const flavorOptions = [
  '可乐冰', '绿豆冰', '西瓜冰', '葡萄冰', '芒果冰',
  '薄荷清凉', '草莓冰', '蓝莓冰', '青提冰', '水蜜桃',
  '烟草', '咖啡', '奶油', '薄荷'
]

const rules = {
  name: [{ required: true, message: 'Product name is required' }],
  category: [{ required: true, message: 'Category is required' }],
  price: [{ required: true, message: 'Price is required' }],
  stock: [{ required: true, message: 'Stock is required' }]
}

function addCustomSpec() {
  form.customSpecs.push({ key: '', value: '' })
}

function removeCustomSpec(index) {
  form.customSpecs.splice(index, 1)
}

async function fetchProducts() {
  loading.value = true
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (filterCategory.value) params.category = filterCategory.value
    if (filterStatus.value) params.status = filterStatus.value
    const res = await adminProductApi.getList(params)
    products.value = res.content || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function showDialog(product = null) {
  if (product) {
    isEdit.value = true
    const productData = { ...product }
    // 确保 flavors 是数组
    if (typeof productData.flavors === 'string') {
      try {
        productData.flavors = JSON.parse(productData.flavors)
      } catch {
        productData.flavors = []
      }
    }
    // 分离必填规格和自定义规格
    const fixedKeys = ['nicotine', 'capacity', 'puffs', 'battery']
    const fixedSpecs = {}
    const customSpecs = []
    if (productData.specs && typeof productData.specs === 'object') {
      Object.entries(productData.specs).forEach(([key, value]) => {
        if (fixedKeys.includes(key)) {
          fixedSpecs[key] = value
        } else {
          customSpecs.push({ key, value: String(value) })
        }
      })
    }
    // 确保必填规格有默认值
    fixedKeys.forEach(k => {
      if (!fixedSpecs[k]) fixedSpecs[k] = ''
    })
    productData.specs = fixedSpecs
    productData.customSpecs = customSpecs
    Object.assign(form, productData)
  } else {
    isEdit.value = false
    Object.assign(form, {
      id: null, name: '', brand: '', category: 'pods', price: 0, originalPrice: null,
      stock: 0, imageUrl: '', description: '', detailDescription: '', flavors: [],
      specs: { nicotine: '', capacity: '', puffs: '', battery: '' },
      customSpecs: []
    })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const data = { ...form }
    // 合并必填规格和自定义规格
    const specsObj = { ...form.specs }
    if (Array.isArray(form.customSpecs)) {
      form.customSpecs.forEach(item => {
        if (item.key && item.value) {
          specsObj[item.key] = item.value
        }
      })
    }
    data.specs = specsObj
    delete data.customSpecs

    if (isEdit.value) {
      await adminProductApi.update(form.id, data)
    } else {
      await adminProductApi.create(data)
    }
    ElMessage.success('Success')
    dialogVisible.value = false
    fetchProducts()
  } catch (error) {
    ElMessage.error('Error')
  }
}

async function toggleStatus(product) {
  try {
    await adminProductApi.toggleStatus(product.id, !product.isActive)
    fetchProducts()
  } catch (error) {
    ElMessage.error('Error')
  }
}

async function deleteProduct(product) {
  try {
    await ElMessageBox.confirm(
      `确定删除商品「${product.name}」吗？删除后可在数据库恢复。`,
      '确认删除',
      { type: 'warning' }
    )
    await adminProductApi.delete(product.id)
    ElMessage.success('删除成功')
    fetchProducts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(fetchProducts)
</script>

<style scoped>
.admin-products {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.img-placeholder {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.specs-grid {
  width: 100%;
}

.spec-row {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
}

.spec-name {
  width: 80px;
  font-size: 13px;
  color: #666;
  flex-shrink: 0;
}
</style>
