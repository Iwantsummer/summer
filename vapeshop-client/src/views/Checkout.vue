<template>
  <div class="checkout-page">
    <header class="header">
      <div class="container">
        <div class="header-content">
          <span class="back-btn" @click="$router.back()">&lt;</span>
          <h1>{{ $t('common.checkout') }}</h1>
          <div></div>
        </div>
      </div>
    </header>

    <div class="container">
      <div class="checkout-content">
        <!-- Left: Address + Product Cards -->
        <div class="checkout-left">
          <!-- Shipping Address -->
          <div class="section-box">
            <div class="section-header">
              <h3>{{ $t('order.shippingAddress') }}</h3>
              <el-button size="small" type="primary" text @click="goToAddAddress">
                {{ $t('address.addAddress') }}
              </el-button>
            </div>
            <div v-if="addresses.length > 0" class="address-list">
              <div
                v-for="addr in addresses"
                :key="addr.id"
                class="address-card"
                :class="{ selected: selectedAddressId === addr.id }"
                @click="selectedAddressId = addr.id"
              >
                <div class="address-info" @click.stop>
                  <p class="name">{{ addr.name }} {{ addr.phone }}</p>
                  <p class="detail">{{ getCountryName(addr.country) }} {{ addr.city }} {{ addr.district }} {{ addr.detail }}</p>
                </div>
                <div class="address-actions">
                  <el-button size="small" text type="primary" @click="editAddress(addr)">
                    {{ $t('common.edit') }}
                  </el-button>
                  <el-radio v-model="selectedAddressId" :value="addr.id" />
                </div>
              </div>
            </div>
            <div v-else class="no-address">
              <el-button type="primary" @click="goToAddAddress">{{ $t('address.addAddress') }}</el-button>
            </div>
          </div>

          <!-- Product Cards + Order Notes -->
          <div class="section-box">
            <h3>{{ $t('cart.title') }}</h3>
            <div class="product-cards">
              <div v-for="item in cartStore.items" :key="item.id" class="product-card">
                <img v-if="item.imageUrl" :src="item.imageUrl" class="product-image" />
                <div class="product-placeholder" v-else>No Image</div>
                <div class="product-info">
                  <p class="product-name">{{ item.name }}</p>
                  <div class="product-meta">
                    <span v-if="item.flavor" class="product-flavor">{{ item.flavor }}</span>
                    <span class="product-qty">x{{ item.quantity }}</span>
                  </div>
                </div>
                <span class="product-price">${{ (item.price * item.quantity).toFixed(2) }}</span>
                <el-button type="danger" :icon="Delete" circle @click="removeItem(item.id, item.flavor)" />
              </div>
            </div>

            <!-- Order Notes -->
            <div class="order-notes-section">
              <label>{{ locale === 'zh' ? '订单备注' : 'Order Notes' }}</label>
              <el-input
                v-model="orderNotes"
                type="textarea"
                :rows="2"
                :placeholder="locale === 'zh' ? '请输入订单备注（可选）' : 'Enter order notes (optional)'"
              />
            </div>
          </div>
        </div>

        <!-- Right: Order Summary -->
        <div class="order-summary">
          <div class="section-box">
            <!-- Payment Method -->
            <div class="payment-section">
              <div class="payment-tabs">
                <div class="payment-tab" :class="{ active: paymentMethod === 'paypal' }" @click="paymentMethod = 'paypal'">
                  <span class="payment-icon">₿</span>
                  <span>{{ $t('payment.paypal') }}</span>
                </div>
                <div class="payment-tab" :class="{ active: paymentMethod === 'stripe' }" @click="paymentMethod = 'stripe'">
                  <span class="payment-icon">💳</span>
                  <span>{{ $t('payment.creditCard') }}</span>
                </div>
              </div>

              <!-- PayPal Payment Info -->
              <div v-if="paymentMethod === 'paypal'" class="payment-info">
                <div class="paypal-info-box">
                  <p class="paypal-title">PayPal</p>
                  <p class="paypal-desc">{{ locale === 'zh' ? '点击下方按钮完成支付' : 'Click the button below to complete payment' }}</p>
                  <div id="paypal-button-container" class="paypal-button"></div>
                </div>
              </div>

              <!-- Stripe Credit Card Info -->
              <div v-if="paymentMethod === 'stripe'" class="payment-info">
                <div class="stripe-info">
                  <p class="stripe-title">{{ locale === 'zh' ? '信用卡支付' : 'Credit Card Payment' }}</p>
                  <div id="card-element" class="stripe-card-element"></div>
                  <div id="card-errors" class="stripe-error" v-if="cardError">{{ cardError }}</div>
                </div>
              </div>
            </div>

            <el-divider />

            <!-- Totals -->
            <div class="summary-row">
              <span>{{ $t('common.subtotal') }}</span>
              <span>${{ cartStore.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="summary-row">
              <span>{{ locale === 'zh' ? '运费' : 'Shipping' }}</span>
              <span>{{ locale === 'zh' ? '免费' : 'Free' }}</span>
            </div>
            <div class="summary-row total">
              <span>{{ $t('common.total') }}</span>
              <span class="total-amount">${{ cartStore.totalAmount.toFixed(2) }}</span>
            </div>

            <el-button
              type="primary"
              size="large"
              style="width: 100%; margin-top: 16px"
              :loading="loading"
              :disabled="!selectedAddressId && addresses.length > 0"
              @click="handlePay"
            >
              {{ locale === 'zh' ? '提交订单' : 'Place Order' }}
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { orderApi, paymentApi } from '@/api'
import { useCartStore } from '@/store/cart'
import { useAddressStore } from '@/store/address'

const { locale } = useI18n()
const router = useRouter()
const cartStore = useCartStore()
const addressStore = useAddressStore()

const loading = ref(false)
const paymentMethod = ref('paypal')
const selectedAddressId = ref(null)
const addresses = ref([])
const orderNotes = ref('')
const createdOrderId = ref(null)

// Stripe
const stripe = ref(null)
const elements = ref(null)
const cardElement = ref(null)
const cardError = ref('')

// PayPal
const paypalScriptLoaded = ref(false)

const countryNames = {
  US: '美国', CN: '中国', UK: '英国', CA: '加拿大',
  AU: '澳大利亚', JP: '日本', DE: '德国', FR: '法国'
}

function getCountryName(code) {
  return countryNames[code] || code
}

function goToAddAddress() {
  router.push('/address/edit')
}

function editAddress(addr) {
  router.push(`/address/edit/${addr.id}`)
}

function removeItem(id, flavor) {
  cartStore.removeItem(id, flavor)
}

async function handlePay() {
  if (cartStore.items.length === 0) {
    ElMessage.error(locale.value === 'zh' ? '购物车为空' : 'Cart is empty')
    return
  }

  loading.value = true
  try {
    const orderData = {
      addressId: selectedAddressId.value,
      paymentMethod: paymentMethod.value,
      orderNotes: orderNotes.value || null,
      items: cartStore.items.map(item => ({
        productId: item.id,
        quantity: item.quantity,
        price: item.price,
        flavor: item.flavor || null,
        notes: item.notes || null
      }))
    }

    // Create order first
    const orderResponse = await orderApi.create(orderData)
    createdOrderId.value = orderResponse.id

    // Handle payment based on method
    if (paymentMethod.value === 'paypal') {
      // PayPal payment is handled by the PayPal SDK button
      // Just show info message
      ElMessage.info(locale.value === 'zh' ? '请点击 PayPal 按钮完成支付' : 'Please click PayPal button to complete payment')
    } else if (paymentMethod.value === 'stripe') {
      await handleStripePayment(createdOrderId.value)
    }

    // Don't clear cart here - will be cleared after payment success
    ElMessage.success(locale.value === 'zh' ? '订单已创建，请完成支付' : 'Order created, please complete payment')

  } catch (error) {
    ElMessage.error(error.message || error.response?.data?.message || (locale.value === 'zh' ? '创建订单失败' : 'Failed to create order'))
    loading.value = false
  }
}

async function handleStripePayment(orderId) {
  try {
    const response = await paymentApi.create(orderId, 'stripe')
    if (response.paymentInfo && response.paymentInfo.clientSecret) {
      // Confirm payment with Stripe
      const { error, paymentIntent } = await stripe.value.confirmCardPayment(
        response.paymentInfo.clientSecret,
        {
          payment_method: {
            card: cardElement.value
          }
        }
      )

      if (error) {
        cardError.value = error.message
        ElMessage.error(locale.value === 'zh' ? '支付失败' : 'Payment failed')
      } else if (paymentIntent.status === 'succeeded') {
        // Payment successful
        cartStore.clearCart()
        ElMessage.success(locale.value === 'zh' ? '支付成功' : 'Payment successful')
        router.push('/orders')
      }
    }
    loading.value = false
  } catch (error) {
    ElMessage.error(locale.value === 'zh' ? '创建Stripe支付失败' : 'Failed to create Stripe payment')
    loading.value = false
  }
}

onMounted(async () => {
  await addressStore.fetchAddresses()
  addresses.value = addressStore.addresses
  const defaultAddr = addresses.value.find(a => a.isDefault)
  if (defaultAddr) {
    selectedAddressId.value = defaultAddr.id
  } else if (addresses.value.length > 0) {
    selectedAddressId.value = addresses.value[0].id
  }

  // Initialize PayPal SDK
  loadPayPalSDK()
})

// Watch for payment method changes
watch(paymentMethod, async (newMethod) => {
  await nextTick()
  if (newMethod === 'paypal') {
    renderPayPalButton()
  } else if (newMethod === 'stripe') {
    initStripe()
  }
})

function loadPayPalSDK() {
  if (window.paypal) {
    paypalScriptLoaded.value = true
    renderPayPalButton()
    return
  }

  const script = document.createElement('script')
  script.src = 'https://www.paypal.com/sdk/js?client-id=sb'
  script.async = true
  script.onload = () => {
    paypalScriptLoaded.value = true
    renderPayPalButton()
  }
  document.body.appendChild(script)
}

function renderPayPalButton() {
  if (!window.paypal || !paypalScriptLoaded.value) return

  const container = document.getElementById('paypal-button-container')
  if (!container) return

  container.innerHTML = ''

  window.paypal.Buttons({
    createOrder: async (data, actions) => {
      if (!createdOrderId.value) {
        ElMessage.error(locale.value === 'zh' ? '请先创建订单' : 'Please create order first')
        return
      }
      return createdOrderId.value.toString()
    },
    onApprove: async (data, actions) => {
      try {
        await paymentApi.capturePaypalOrder(createdOrderId.value, data.orderID)
        cartStore.clearCart()
        ElMessage.success(locale.value === 'zh' ? '支付成功' : 'Payment successful')
        router.push('/orders')
      } catch (error) {
        ElMessage.error(locale.value === 'zh' ? '支付确认失败' : 'Payment confirmation failed')
      }
      loading.value = false
    },
    onCancel: (data) => {
      ElMessage.info(locale.value === 'zh' ? '支付已取消' : 'Payment cancelled')
      loading.value = false
    },
    onError: (err) => {
      ElMessage.error(locale.value === 'zh' ? 'PayPal支付错误' : 'PayPal payment error')
      loading.value = false
    }
  }).render('#paypal-button-container')
}

async function initStripe() {
  await nextTick()
  if (!window.Stripe) {
    const script = document.createElement('script')
    script.src = 'https://js.stripe.com/v3/'
    script.onload = () => createStripeElements()
    document.body.appendChild(script)
  } else {
    createStripeElements()
  }
}

function createStripeElements() {
  // Note: In production, you would use your actual publishable key from backend
  // For now, we'll show a placeholder
  const container = document.getElementById('card-element')
  if (container) {
    container.innerHTML = '<p style="color: #666; font-size: 13px;">Stripe card form will be loaded here</p>'
  }
}
</script>

<style scoped>
.container {
  max-width: 1000px;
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
  font-size: 20px;
  cursor: pointer;
  width: 32px;
  color: #409eff;
}

.header h1 {
  font-size: 16px;
  margin: 0;
}

.checkout-content {
  display: flex;
  gap: 20px;
  padding-bottom: 20px;
}

.checkout-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-box {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #ebeef5;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-header h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.address-card:hover {
  border-color: #409eff;
}

.address-card.selected {
  border-color: #409eff;
  background: #ecf5ff;
}

.address-info {
  flex: 1;
}

.address-info .name {
  font-weight: 600;
  margin-bottom: 4px;
  font-size: 14px;
}

.address-info .detail {
  color: #666;
  font-size: 13px;
}

.address-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.no-address {
  text-align: center;
  padding: 20px;
}

/* Payment Tabs */
.payment-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.payment-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.payment-tab:hover {
  border-color: #409eff;
}

.payment-tab.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.payment-icon {
  font-size: 20px;
}

/* Payment Section */
.payment-section {
  margin-bottom: 8px;
}

.payment-info {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-top: 12px;
}

.paypal-qr {
  display: flex;
  gap: 20px;
  align-items: center;
}

.qr-placeholder {
  width: 120px;
  height: 120px;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.qr-placeholder p {
  font-size: 11px;
  color: #666;
  margin: 8px 0 0;
}

.paypal-info {
  flex: 1;
}

.paypal-title {
  font-size: 18px;
  font-weight: 600;
  color: #003087;
  margin: 0 0 4px;
}

.paypal-desc {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.card-form {
  max-width: 300px;
}

.stripe-info {
  text-align: center;
}

.stripe-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 16px;
}

.stripe-card-element {
  padding: 12px;
  border: 1px solid #d9d9d9;
  border-radius: 8px;
  background: #fff;
}

.stripe-error {
  color: #ff4d4f;
  font-size: 13px;
  margin-top: 8px;
}

.paypal-info-box {
  text-align: center;
}

.paypal-button {
  max-width: 300px;
  margin: 0 auto;
}

/* Order Summary */
.order-summary {
  width: 340px;
  flex-shrink: 0;
}

.order-summary h3 {
  margin: 0 0 12px;
  font-size: 15px;
}

.product-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.product-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  background: #fafafa;
  border-radius: 8px;
}

.product-image {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 6px;
  background: #fff;
}

.product-placeholder {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8e8e8;
  border-radius: 6px;
  font-size: 10px;
  color: #999;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 13px;
  font-weight: 500;
  margin: 0 0 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-meta {
  display: flex;
  gap: 8px;
  align-items: center;
}

.product-flavor {
  font-size: 11px;
  color: #409eff;
  background: #ecf5ff;
  padding: 1px 6px;
  border-radius: 3px;
}

.product-qty {
  font-size: 12px;
  color: #666;
  margin: 0;
}

.product-price {
  font-weight: 600;
  font-size: 14px;
}

.order-notes-section {
  margin-top: 12px;
}

.order-notes-section label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 6px;
  color: #666;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  margin-bottom: 8px;
  color: #666;
}

.summary-row.total {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #e8e8e8;
}

.total-amount {
  color: #409eff;
  font-size: 18px;
}

@media (max-width: 768px) {
  .checkout-content {
    flex-direction: column;
  }

  .order-summary {
    width: 100%;
  }
}
</style>
