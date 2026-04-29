import { api } from './index'

// 创建支付
export const createPayment = (orderId, paymentMethod) => {
  return api.post('/payments/create', { orderId, paymentMethod })
}

// 创建 PayPal 订单
export const createPaypalOrder = (orderId) => {
  return api.post('/payments/paypal/create', { orderId })
}

// 捕获 PayPal 订单
export const capturePaypalOrder = (orderId, paypalOrderId) => {
  return api.post('/payments/paypal/capture', { orderId, paypalOrderId })
}

// 创建 Stripe PaymentIntent
export const createStripeIntent = (orderId) => {
  return api.post('/payments/stripe/create-intent', { orderId })
}

// 确认 Stripe 支付
export const confirmStripePayment = (orderId, paymentIntentId) => {
  return api.post('/payments/stripe/confirm', { orderId, paymentIntentId })
}

// 查询支付状态
export const getPaymentStatus = (orderId) => {
  return api.get(`/payments/order/${orderId}`)
}
