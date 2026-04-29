<template>
  <div class="payment-result-page">
    <header class="header">
      <div class="container">
        <div class="header-content">
          <span class="back-btn" @click="goHome">&lt;</span>
          <h1>{{ $t('payment.title') }}</h1>
          <div></div>
        </div>
      </div>
    </header>

    <div class="container">
      <div class="result-content">
        <!-- Loading State -->
        <div v-if="loading" class="result-card">
          <div class="loading-spinner"></div>
          <p>{{ $t('payment.processing') }}</p>
        </div>

        <!-- Success State -->
        <div v-else-if="status === 'success'" class="result-card success">
          <div class="result-icon success-icon">✓</div>
          <h2>{{ $t('payment.success') }}</h2>
          <div class="order-info">
            <div class="info-row">
              <span>{{ $t('order.orderNo') }}:</span>
              <span class="order-no">{{ orderNo }}</span>
            </div>
            <div class="info-row">
              <span>{{ $t('payment.amount') }}:</span>
              <span class="amount">${{ amount }}</span>
            </div>
            <div class="info-row">
              <span>{{ $t('payment.method') }}:</span>
              <span>{{ getPaymentMethodName(paymentMethod) }}</span>
            </div>
          </div>
          <p class="success-message">
            {{ locale === 'zh' ? '您的订单已支付成功，我们将尽快为您发货！' : 'Your payment was successful. We will ship your order soon!' }}
          </p>
          <div class="action-buttons">
            <el-button type="primary" @click="goToOrders">{{ $t('order.myOrders') }}</el-button>
            <el-button @click="goHome">{{ locale === 'zh' ? '继续购物' : 'Continue Shopping' }}</el-button>
          </div>
        </div>

        <!-- Failed State -->
        <div v-else-if="status === 'failed'" class="result-card failed">
          <div class="result-icon failed-icon">✕</div>
          <h2>{{ $t('payment.failed') }}</h2>
          <p class="fail-message">
            {{ failReason || (locale === 'zh' ? '支付失败，请重试' : 'Payment failed, please try again') }}
          </p>
          <div class="action-buttons">
            <el-button type="primary" @click="retryPayment">{{ $t('payment.retry') }}</el-button>
            <el-button @click="goToCheckout">{{ locale === 'zh' ? '返回购物车' : 'Back to Cart' }}</el-button>
          </div>
        </div>

        <!-- Pending State -->
        <div v-else-if="status === 'pending'" class="result-card pending">
          <div class="result-icon pending-icon">⏳</div>
          <h2>{{ locale === 'zh' ? '支付处理中' : 'Payment Processing' }}</h2>
          <p class="pending-message">
            {{ locale === 'zh' ? '您的支付正在处理中，请稍后查询订单状态' : 'Your payment is being processed. Please check your order status later.' }}
          </p>
          <div class="action-buttons">
            <el-button @click="checkStatus">{{ locale === 'zh' ? '查询状态' : 'Check Status' }}</el-button>
            <el-button @click="goHome">{{ locale === 'zh' ? '继续购物' : 'Continue Shopping' }}</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { paymentApi } from '@/api'

const { locale } = useI18n()
const route = useRoute()
const router = useRouter()

const loading = ref(true)
const status = ref('')
const orderNo = ref('')
const amount = ref('')
const paymentMethod = ref('')
const failReason = ref('')

function getPaymentMethodName(method) {
  const names = {
    alipay: locale.value === 'zh' ? '支付宝' : 'Alipay',
    paypal: 'PayPal',
    stripe: locale.value === 'zh' ? '信用卡' : 'Credit Card'
  }
  return names[method] || method
}

function goHome() {
  router.push('/')
}

function goToOrders() {
  router.push('/orders')
}

function goToCheckout() {
  router.push('/cart')
}

async function checkStatus() {
  const orderId = route.query.orderId
  if (!orderId) return

  try {
    const response = await paymentApi.getPaymentStatus(orderId)
    if (response && response.paymentStatus) {
      status.value = response.paymentStatus.toLowerCase() === 'success' ? 'success' : 'pending'
    }
  } catch (error) {
    ElMessage.error(locale.value === 'zh' ? '查询失败' : 'Check failed')
  }
}

async function retryPayment() {
  const orderId = route.query.orderId
  if (!orderId) return
  // Navigate back to checkout with the order
  router.push({ path: '/checkout', query: { orderId } })
}

onMounted(() => {
  const { status: queryStatus, orderId, tradeNo, error } = route.query

  status.value = queryStatus || ''
  orderNo.value = tradeNo || orderId || ''
  paymentMethod.value = route.query.paymentMethod || ''

  if (error) {
    failReason.value = error
  }

  loading.value = false
})
</script>

<style scoped>
.container {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 16px;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  padding: 12px 0;
  margin-bottom: 16px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-btn {
  font-size: 20px;
  cursor: pointer;
  width: 32px;
  color: #409eff;
}

.header h1 {
  font-size: 16px;
  margin: 0;
}

.result-content {
  padding: 20px 0;
}

.result-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.result-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  margin: 0 auto 20px;
}

.success-icon {
  background: #e7f7e7;
  color: #52c41a;
}

.failed-icon {
  background: #fff1f0;
  color: #ff4d4f;
}

.pending-icon {
  background: #fffbe6;
  color: #faad14;
}

.result-card h2 {
  margin: 0 0 16px;
  font-size: 24px;
}

.order-info {
  background: #fafafa;
  border-radius: 8px;
  padding: 16px;
  margin: 16px 0;
  text-align: left;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}

.info-row:last-child {
  border-bottom: none;
}

.order-no {
  font-weight: 600;
  color: #409eff;
}

.amount {
  font-weight: 600;
  color: #52c41a;
}

.success-message,
.fail-message,
.pending-message {
  color: #666;
  margin-bottom: 24px;
  line-height: 1.6;
}

.action-buttons {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.loading-spinner {
  width: 60px;
  height: 60px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #409eff;
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
