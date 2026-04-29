<template>
  <div class="orders-page">
    <header class="header">
      <div class="container">
        <div class="header-content">
          <span class="back-btn" @click="$router.back()">‹</span>
          <h1>{{ $t('order.myOrders') }}</h1>
          <div style="width: 32px"></div>
        </div>
      </div>
    </header>

    <div class="container">
      <div v-loading="loading">
        <div v-if="!loading && orders.length === 0" class="no-data">
          <el-empty :description="$t('common.noData')" />
        </div>

        <div v-else class="orders-list">
          <div
            v-for="order in orders"
            :key="order.id"
            class="order-card"
            :class="'card-' + order.status"
          >
            <!-- 状态色带 -->
            <div class="status-stripe"></div>

            <!-- 订单头部 -->
            <div class="order-header">
              <div class="header-left">
                <span class="order-no">{{ order.orderNo }}</span>
                <span class="order-date">{{ formatDate(order.createdAt) }}</span>
              </div>
              <el-tag :type="getStatusType(order.status)" size="small" effect="dark">
                {{ $t(`order.status.${order.status}`) }}
              </el-tag>
            </div>

            <!-- 商品列表 -->
            <div class="order-items">
              <div v-for="item in order.items" :key="item.productId" class="order-item">
                <img v-if="item.imageUrl" :src="item.imageUrl" class="item-image" />
                <div v-else class="item-image item-icon">{{ getCategoryEmoji(item.name) }}</div>
                <div class="item-info">
                  <span class="item-name">{{ item.name }}</span>
                  <div class="item-meta">
                    <span v-if="item.flavor" class="item-flavor">{{ item.flavor }}</span>
                    <span class="item-qty">×{{ item.quantity }}</span>
                  </div>
                </div>
                <span class="item-price">${{ item.subtotal }}</span>
              </div>
            </div>

            <!-- 收货地址 -->
            <div class="order-shipping" v-if="order.shippingAddress">
              <div class="shipping-row">
                <span class="label">{{ locale === 'zh' ? '收货人' : 'Receiver' }}:</span>
                <span>{{ order.shippingAddress.name }} {{ order.shippingAddress.phone }}</span>
              </div>
              <div class="shipping-row">
                <span class="label">{{ locale === 'zh' ? '地址' : 'Address' }}:</span>
                <span>{{ getCountryName(order.shippingAddress.country) }} {{ order.shippingAddress.city }} {{ order.shippingAddress.district }} {{ order.shippingAddress.detail }}</span>
              </div>
            </div>

            <!-- 订单备注 -->
            <div class="order-notes" v-if="order.orderNotes">
              <i class="bi bi-chat-left-text"></i>
              <span>{{ order.orderNotes }}</span>
            </div>

            <!-- 底部 -->
            <div class="order-footer">
              <span class="total">{{ $t('common.total') }}: <strong>${{ order.totalAmount }}</strong></span>
              <el-button
                v-if="order.trackingNumber"
                type="primary"
                size="small"
                plain
                @click="trackOrder(order)"
              >
                {{ $t('order.viewLogistics') }}
              </el-button>
            </div>
          </div>
        </div>

        <el-pagination
          v-if="total > 0"
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          @current-change="fetchOrders"
          layout="prev, pager, next"
          style="margin-top: 20px; justify-content: center; padding-bottom: 30px"
        />
      </div>
    </div>

    <!-- 物流追踪弹窗 -->
    <el-dialog v-model="trackingVisible" :title="$t('logistics.title')" width="450px">
      <div v-if="trackingData" class="tracking-info">
        <p><strong>{{ $t('order.trackingNumber') }}:</strong> {{ trackingData.trackingNumber }}</p>
        <el-divider />
        <div v-for="(event, idx) in trackingData.events" :key="idx" class="tracking-event">
          <div class="event-time">{{ event.time }}</div>
          <div class="event-dot"></div>
          <div class="event-content">
            <span class="event-status">{{ event.status }}</span>
            <span class="event-location">{{ event.location }}</span>
            <p class="event-desc">{{ event.description }}</p>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { orderApi } from '@/api'

const { locale } = useI18n()

const loading = ref(false)
const orders = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const trackingVisible = ref(false)
const trackingData = ref(null)

const countryNames = {
  US: '美国', CN: '中国', UK: '英国', CA: '加拿大',
  AU: '澳大利亚', JP: '日本', DE: '德国', FR: '法国'
}

function getCountryName(code) {
  return countryNames[code] || code || ''
}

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

function getCategoryEmoji(name) {
  if (!name) return '📦'
  const n = name.toLowerCase()
  if (n.includes('pod') || n.includes('烟弹')) return '🍭'
  if (n.includes('device') || n.includes('烟杆')) return '💨'
  if (n.includes('juice') || n.includes('烟油')) return '🧴'
  return '⚡'
}

async function fetchOrders() {
  loading.value = true
  try {
    const res = await orderApi.getMyOrders({ page: currentPage.value - 1, size: pageSize.value })
    const data = Array.isArray(res) ? res : (res.content || [])
    orders.value = data
    total.value = res.totalElements || 0
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || 'Failed to fetch orders')
  } finally {
    loading.value = false
  }
}

async function trackOrder(order) {
  try {
    const data = await orderApi.getTracking(order.id)
    trackingData.value = data
    trackingVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || 'Failed to get tracking info')
  }
}

onMounted(fetchOrders)
</script>

<style scoped>
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 16px;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  padding: 12px 0;
  margin-bottom: 16px;
  position: sticky;
  top: 0;
  z-index: 10;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-btn {
  font-size: 26px;
  cursor: pointer;
  width: 32px;
  color: #409eff;
  line-height: 1;
}

.header h1 {
  font-size: 16px;
  margin: 0;
  font-weight: 600;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-bottom: 4px;
}

/* ---- 订单卡片 ---- */
.order-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  transition: box-shadow 0.2s;
}
.order-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.12);
}

/* 左侧状态色带 */
.status-stripe {
  height: 4px;
}
.card-pending  .status-stripe { background: linear-gradient(90deg, #fa8c16, #ffc53d); }
.card-paid     .status-stripe { background: linear-gradient(90deg, #1890ff, #69c0ff); }
.card-shipped  .status-stripe { background: linear-gradient(90deg, #597ef7, #85a5ff); }
.card-completed .status-stripe { background: linear-gradient(90deg, #52c41a, #95de64); }
.card-cancelled .status-stripe { background: linear-gradient(90deg, #ff4d4f, #ffa39e); }

/* ---- 头部 ---- */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f5f5f5;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.order-no {
  font-weight: 700;
  font-size: 13px;
  color: #1a1a1a;
  letter-spacing: 0.3px;
}

.order-date {
  color: #b0b0b0;
  font-size: 11px;
}

/* ---- 商品列表 ---- */
.order-items {
  padding: 12px 16px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}
.order-item:not(:last-child) {
  border-bottom: 1px solid #f5f5f5;
}

.item-image {
  width: 52px;
  height: 52px;
  object-fit: cover;
  border-radius: 8px;
  background: #f8f9fa;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.item-icon {
  border: 1px solid #eee;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a1a;
  display: block;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-meta {
  display: flex;
  gap: 8px;
  align-items: center;
}

.item-flavor {
  background: #e6f4ff;
  color: #1677ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.item-qty {
  color: #8c8c8c;
  font-size: 12px;
}

.item-price {
  font-weight: 700;
  color: #1a1a1a;
  font-size: 14px;
  flex-shrink: 0;
}

/* ---- 收货地址 ---- */
.order-shipping {
  margin: 0 16px;
  padding: 10px 14px;
  background: #fafafa;
  border-radius: 8px;
  font-size: 13px;
}

.shipping-row {
  display: flex;
  gap: 6px;
  margin-bottom: 4px;
  color: #595959;
}
.shipping-row:last-child { margin-bottom: 0; }

.shipping-row .label {
  color: #8c8c8c;
  flex-shrink: 0;
  font-size: 12px;
  line-height: 1.6;
}

/* ---- 备注 ---- */
.order-notes {
  margin: 10px 16px 0;
  padding: 8px 12px;
  background: #fffbe6;
  border-radius: 6px;
  font-size: 12px;
  color: #ad6800;
  display: flex;
  align-items: flex-start;
  gap: 6px;
  border: 1px solid #ffe58f;
}
.order-notes i { margin-top: 1px; flex-shrink: 0; }

/* ---- 底部 ---- */
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #f5f5f5;
  margin-top: 10px;
}

.total {
  font-size: 14px;
  color: #595959;
}
.total strong {
  color: #f51900;
  font-size: 17px;
}

.no-data {
  padding: 60px 0;
  text-align: center;
}

/* ---- 物流弹窗 ---- */
.tracking-info p { margin: 0; }

.tracking-event {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  position: relative;
}

.tracking-event:not(:last-child)::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 28px;
  bottom: -12px;
  width: 2px;
  background: #e0e0e0;
}

.event-time { font-size: 11px; color: #999; min-width: 90px; }

.event-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #409eff;
  flex-shrink: 0;
  margin-top: 2px;
}

.event-status { font-weight: 600; display: block; font-size: 13px; }
.event-location { font-size: 11px; color: #666; }
.event-desc { margin: 4px 0 0; font-size: 12px; color: #333; }
</style>
