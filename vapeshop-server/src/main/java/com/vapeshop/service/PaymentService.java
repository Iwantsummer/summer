package com.vapeshop.service;

import com.vapeshop.dto.PaymentResponse;
import com.vapeshop.dto.PaymentStatusResponse;

public interface PaymentService {
    /**
     * 创建支付
     */
    PaymentResponse createPayment(Long orderId, String paymentMethod);

    /**
     * 查询支付状态
     */
    PaymentStatusResponse getPaymentStatus(Long orderId);

    /**
     * 处理PayPal支付捕获
     */
    void capturePaypalPayment(Long orderId, String paypalOrderId);

    /**
     * 确认Stripe支付
     */
    void confirmStripePayment(Long orderId, String paymentIntentId);
}
