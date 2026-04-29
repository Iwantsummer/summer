package com.vapeshop.service.impl;

import com.vapeshop.config.PaymentConfig;
import com.vapeshop.dto.PaymentResponse;
import com.vapeshop.dto.PaymentStatusResponse;
import com.vapeshop.entity.Order;
import com.vapeshop.entity.PaymentTransaction;
import com.vapeshop.exception.BusinessException;
import com.vapeshop.exception.PaymentException;
import com.vapeshop.repository.OrderRepository;
import com.vapeshop.repository.PaymentTransactionRepository;
import com.vapeshop.service.PaymentService;
import com.vapeshop.service.PaymentStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final Map<String, PaymentStrategy> paymentStrategies;
    private final OrderRepository orderRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentConfig paymentConfig;

    public PaymentServiceImpl(
            java.util.List<PaymentStrategy> strategies,
            OrderRepository orderRepository,
            PaymentTransactionRepository transactionRepository,
            PaymentConfig paymentConfig) {
        this.paymentStrategies = new java.util.HashMap<>();
        for (PaymentStrategy strategy : strategies) {
            this.paymentStrategies.put(strategy.getPaymentMethod().toLowerCase(), strategy);
        }
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
        this.paymentConfig = paymentConfig;
    }

    @Override
    @Transactional
    public PaymentResponse createPayment(Long orderId, String paymentMethod) {
        // Get order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));

        // Check if order already paid
        if ("paid".equalsIgnoreCase(order.getStatus()) ||
            "PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new BusinessException("ORDER_ALREADY_PAID", "Order already paid");
        }

        // Get payment strategy
        PaymentStrategy strategy = paymentStrategies.get(paymentMethod.toLowerCase());
        if (strategy == null) {
            throw new PaymentException("Unsupported payment method: " + paymentMethod, paymentMethod);
        }

        // Create payment
        PaymentResponse.PaymentInfo paymentInfo = strategy.createPayment(order);

        // Build response
        PaymentResponse response = new PaymentResponse();
        response.setOrderId(orderId);
        response.setPaymentMethod(paymentMethod);

        // Add Stripe publishable key if using Stripe
        if ("stripe".equalsIgnoreCase(paymentMethod)) {
            paymentInfo.setPublishableKey(paymentConfig.getStripe().getPublishableKey());
        }

        response.setPaymentInfo(paymentInfo);

        return response;
    }

    @Override
    public PaymentStatusResponse getPaymentStatus(Long orderId) {
        PaymentTransaction transaction = transactionRepository.findByOrderId(orderId)
                .orElse(null);

        if (transaction == null) {
            return null;
        }

        Order order = orderRepository.findById(orderId).orElse(null);

        PaymentStatusResponse response = new PaymentStatusResponse();
        response.setOrderId(orderId);
        response.setPaymentMethod(transaction.getPaymentMethod());
        response.setPaymentStatus(transaction.getStatus());
        response.setTransactionId(transaction.getTransactionId());
        response.setAmount(transaction.getAmount());
        response.setCurrency(transaction.getCurrency());

        if (order != null) {
            response.setPaidAt(transaction.getUpdatedAt());
        }

        return response;
    }

    @Override
    @Transactional
    public void capturePaypalPayment(Long orderId, String paypalOrderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));

        PaymentStrategy strategy = paymentStrategies.get("paypal");
        if (strategy instanceof PaypalServiceImpl) {
            ((PaypalServiceImpl) strategy).capturePayment(paypalOrderId, orderId);
        }
    }

    @Override
    @Transactional
    public void confirmStripePayment(Long orderId, String paymentIntentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));

        PaymentStrategy strategy = paymentStrategies.get("stripe");
        if (strategy instanceof StripeServiceImpl) {
            ((StripeServiceImpl) strategy).confirmPayment(paymentIntentId, orderId);
        }
    }

    /**
     * Handle payment return callback
     */
    public boolean handleReturn(String paymentMethod, Map<String, String> params) {
        PaymentStrategy strategy = paymentStrategies.get(paymentMethod.toLowerCase());
        if (strategy != null) {
            return strategy.handleReturn(params);
        }
        return false;
    }

    /**
     * Handle payment notify callback
     */
    public boolean handleNotify(String paymentMethod, Map<String, String> params) {
        PaymentStrategy strategy = paymentStrategies.get(paymentMethod.toLowerCase());
        if (strategy != null) {
            return strategy.handleNotify(params);
        }
        return false;
    }
}
