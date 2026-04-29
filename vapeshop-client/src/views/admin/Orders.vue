<template>
  <div class="admin-orders">
    <div class="header">
      <h2>{{ $t('admin.orderManagement') }}</h2>
      <div class="filters">
        <el-select v-model="statusFilter" @change="fetchOrders" placeholder="All Status" clearable style="width: 120px">
          <el-option label="Pending" value="pending" />
          <el-option label="Paid" value="paid" />
          <el-option label="Shipped" value="shipped" />
          <el-option label="Completed" value="completed" />
          <el-option label="Cancelled" value="cancelled" />
        </el-select>
      </div>
    </div>

    <el-table v-loading="loading" :data="orders" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column :label="$t('order.orderNumber')" width="140">
        <template #default="{ row }">{{ row.orderNo }}</template>
      </el-table-column>
      <el-table-column :label="$t('auth.email')" width="180">
        <template #default="{ row }">{{ row.userEmail || row.shippingAddress?.name }}</template>
      </el-table-column>
      <el-table-column prop="totalAmount" :label="$t('order.totalAmount')" width="100">
        <template #default="{ row }">${{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column :label="$t('order.orderStatus')" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ $t(`order.status.${row.status}`) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="$t('order.shippingAddress')" min-width="180">
        <template #default="{ row }">
          <span v-if="row.shippingAddress">
            {{ row.shippingAddress.name }}, {{ row.shippingAddress.city }}
          </span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('order.trackingNumber')" width="140">
        <template #default="{ row }">{{ row.trackingNumber || '-' }}</template>
      </el-table-column>
      <el-table-column :label="$t('order.orderDate')" width="100">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column :label="$t('common.actions')" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row)">{{ $t('common.view') }}</el-button>
          <el-button v-if="row.status === 'pending' || row.status === 'paid'" size="small" type="primary" @click="showShipDialog(row)">
            {{ $t('admin.shipOrder') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="total > 0"
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="total"
      @current-change="fetchOrders"
      layout="total, prev, pager, next"
      style="margin-top: 20px; justify-content: center"
    />

    <el-dialog v-model="detailVisible" :title="$t('order.orderNumber') + ': ' + (selectedOrder?.orderNo || '')" width="700px">
      <div v-if="selectedOrder">
        <div class="order-status-bar" :class="'status-' + selectedOrder.status">
          <span class="status-dot"></span>
          <span class="status-text">{{ $t(`order.status.${selectedOrder.status}`) }}</span>
        </div>

        <h4>{{ locale === 'zh' ? '订单商品' : 'Order Items' }}</h4>
        <el-table :data="selectedOrder.items" stripe size="small">
          <el-table-column prop="name" :label="$t('admin.productName')" min-width="140" />
          <el-table-column prop="flavor" :label="locale === 'zh' ? '口味' : 'Flavor'" width="100" />
          <el-table-column prop="quantity" :label="$t('common.quantity')" width="70" />
          <el-table-column :label="$t('common.price')" width="80">
            <template #default="{ row }">${{ row.price }}</template>
          </el-table-column>
          <el-table-column :label="$t('common.subtotal')" width="80">
            <template #default="{ row }">${{ row.subtotal }}</template>
          </el-table-column>
        </el-table>
        <el-divider />
        <div v-if="selectedOrder.shippingAddress">
          <p><strong>{{ $t('order.shippingAddress') }}:</strong></p>
          <p>{{ selectedOrder.shippingAddress.name }} {{ selectedOrder.shippingAddress.phone }}</p>
          <p>{{ selectedOrder.shippingAddress.country }} {{ selectedOrder.shippingAddress.city }} {{ selectedOrder.shippingAddress.district }} {{ selectedOrder.shippingAddress.detail }}</p>
        </div>
        <p style="margin-top: 12px"><strong>{{ $t('order.orderStatus') }}:</strong> {{ $t(`order.status.${selectedOrder.status}`) }}</p>
        <p><strong>{{ $t('payment.paymentMethod') }}:</strong> {{ selectedOrder.paymentMethod }}</p>
        <p v-if="selectedOrder.trackingNumber"><strong>{{ $t('order.trackingNumber') }}:</strong> {{ selectedOrder.trackingNumber }}</p>
        <p v-if="selectedOrder.orderNotes"><strong>{{ locale === 'zh' ? '订单备注' : 'Order Notes' }}:</strong> {{ selectedOrder.orderNotes }}</p>
      </div>
    </el-dialog>

    <el-dialog v-model="shipDialogVisible" :title="$t('admin.shipOrder')" width="400px">
      <el-form :model="shipForm" label-position="top">
        <el-form-item :label="$t('order.trackingNumber')">
          <el-input v-model="shipForm.trackingNumber" :placeholder="$t('admin.enterTracking')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleShip">{{ $t('admin.shipOrder') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { adminOrderApi } from '@/api'

const { locale } = useI18n()

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const statusFilter = ref('')
const detailVisible = ref(false)
const shipDialogVisible = ref(false)
const selectedOrder = ref(null)
const shipForm = reactive({ trackingNumber: '' })

function formatDate(date) {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}

function getStatusType(status) {
  const types = {
    pending: 'warning',
    paid: 'success',
    shipped: 'primary',
    completed: 'info',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const res = await adminOrderApi.getList(params)
    orders.value = res.content || []
    total.value = res.totalElements || 0
  } catch (error) {
    console.error(error)
    ElMessage.error('Failed to fetch orders')
  } finally {
    loading.value = false
  }
}

function showDetail(order) {
  selectedOrder.value = order
  detailVisible.value = true
}

function showShipDialog(order) {
  selectedOrder.value = order
  shipForm.trackingNumber = ''
  shipDialogVisible.value = true
}

async function handleShip() {
  if (!shipForm.trackingNumber) {
    ElMessage.error(locale.value === 'zh' ? '请输入物流单号' : 'Please enter tracking number')
    return
  }
  try {
    await adminOrderApi.ship(selectedOrder.value.id, shipForm.trackingNumber)
    ElMessage.success(locale.value === 'zh' ? '发货成功' : 'Shipped successfully')
    shipDialogVisible.value = false
    fetchOrders()
  } catch (error) {
    ElMessage.error(error.message || (locale.value === 'zh' ? '发货失败' : 'Failed to ship'))
  }
}

onMounted(fetchOrders)
</script>

<style scoped>
.admin-orders {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.header {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filters {
  display: flex;
  gap: 12px;
}

.order-status-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  font-weight: 600;
  font-size: 14px;
}
.order-status-bar .status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
.order-status-bar .status-text {
  font-size: 14px;
}

.status-pending  { background: #fff8e6; color: #fa8c16; }
.status-pending .status-dot { background: #fa8c16; }
.status-paid     { background: #e6f7ff; color: #1890ff; }
.status-paid .status-dot { background: #1890ff; }
.status-shipped  { background: #f0f5ff; color: #597ef7; }
.status-shipped .status-dot { background: #597ef7; }
.status-completed { background: #f6ffed; color: #52c41a; }
.status-completed .status-dot { background: #52c41a; }
.status-cancelled { background: #fff1f0; color: #ff4d4f; }
.status-cancelled .status-dot { background: #ff4d4f; }
</style>
