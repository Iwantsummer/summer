package com.vapeshop.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.net.Webhook;
import com.vapeshop.config.PaymentConfig;
import com.vapeshop.dto.PaymentResponse;
import com.vapeshop.entity.Order;
import com.vapeshop.entity.PaymentStatus;
import com.vapeshop.entity.PaymentTransaction;
import com.vapeshop.exception.PaymentException;
import com.vapeshop.repository.OrderRepository;
import com.vapeshop.repository.PaymentTransactionRepository;
import com.vapeshop.service.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class StripeServiceImpl implements PaymentStrategy {

    private final PaymentConfig paymentConfig;
    private final OrderRepository orderRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StripeServiceImpl(PaymentConfig paymentConfig,
                            OrderRepository orderRepository,
                            PaymentTransactionRepository transactionRepository) {
        this.paymentConfig = paymentConfig;
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
        initStripe();
    }

    private void initStripe() {
        PaymentConfig.StripeConfig stripeConfig = paymentConfig.getStripe();
        if (stripeConfig.isEnabled() && stripeConfig.getSecretKey() != null) {
            Stripe.apiKey = stripeConfig.getSecretKey();
        }
    }

    @Override
    public String getPaymentMethod() {
        return "stripe";
    }

    @Override
    public PaymentResponse.PaymentInfo createPayment(Order order) {
        PaymentConfig.StripeConfig stripeConfig = paymentConfig.getStripe();
        if (!stripeConfig.isEnabled()) {
            throw new PaymentException("Stripe is not enabled", "stripe");
        }

        try {
            // Create payment transaction record
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setOrderId(order.getId());
            transaction.setPaymentMethod("stripe");
            transaction.setAmount(order.getTotalAmount());
            transaction.setCurrency("USD");
            transaction.setStatus(PaymentStatus.PENDING.name());
            transactionRepository.save(transaction);

            // Create PaymentIntent
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(order.getTotalAmount().multiply(java.math.BigDecimal.valueOf(100)).longValue())
                .setCurrency("usd")
                .putMetadata("order_no", order.getOrderNo())
                .putMetadata("order_id", order.getId().toString())
                .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            // Update transaction
            transaction.setTransactionId(paymentIntent.getId());
            transactionRepository.save(transaction);

            PaymentResponse.PaymentInfo info = new PaymentResponse.PaymentInfo();
            info.setClientSecret(paymentIntent.getClientSecret());

            return info;

        } catch (StripeException e) {
            throw new PaymentException("Failed to create Stripe payment: " + e.getMessage(), "stripe", "PAYMENT_CREATE_FAILED");
        }
    }

    @Override
    public boolean handleReturn(Map<String, String> params) {
        return true;
    }

    @Override
    public boolean handleNotify(Map<String, String> params) {
        return true;
    }

    /**
     * Confirm PaymentIntent after client-side payment method confirmation
     */
    public void confirmPayment(String paymentIntentId, Long orderId) {
        try {
            PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

            if ("succeeded".equals(paymentIntent.getStatus())) {
                PaymentTransaction transaction = transactionRepository.findByOrderId(orderId).orElse(null);
                if (transaction != null) {
                    transaction.setTransactionId(paymentIntentId);
                    transaction.setStatus(PaymentStatus.SUCCESS.name());
                    transactionRepository.save(transaction);

                    Order order = orderRepository.findById(orderId).orElse(null);
                    if (order != null) {
                        order.setPaymentStatus("PAID");
                        order.setStatus("paid");
                        orderRepository.save(order);
                    }
                }
            }
        } catch (StripeException e) {
            throw new PaymentException("Failed to confirm Stripe payment: " + e.getMessage(), "stripe", "PAYMENT_CONFIRM_FAILED");
        }
    }

    /**
     * Handle Stripe webhook events
     */
    public void handleWebhookEvent(String payload, String sigHeader) {
        PaymentConfig.StripeConfig stripeConfig = paymentConfig.getStripe();

        try {
            // Verify webhook signature
            Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());

            // Parse JSON manually since Event class API varies by version
            JsonNode jsonNode = objectMapper.readTree(payload);
            String eventType = jsonNode.get("type").asText();

            if ("payment_intent.succeeded".equals(eventType)) {
                JsonNode dataObject = jsonNode.get("data").get("object");
                String paymentIntentId = dataObject.get("id").asText();
                String orderIdStr = dataObject.get("metadata").get("order_id").asText();

                Long orderId = Long.parseLong(orderIdStr);
                PaymentTransaction transaction = transactionRepository.findByOrderId(orderId).orElse(null);
                if (transaction != null) {
                    transaction.setTransactionId(paymentIntentId);
                    transaction.setStatus(PaymentStatus.SUCCESS.name());
                    transactionRepository.save(transaction);

                    Order order = orderRepository.findById(orderId).orElse(null);
                    if (order != null) {
                        order.setPaymentStatus("PAID");
                        order.setStatus("paid");
                        orderRepository.save(order);
                    }
                }
            }
        } catch (Exception e) {
            throw new PaymentException("Failed to handle Stripe webhook: " + e.getMessage(), "stripe");
        }
    }

    public String getPublishableKey() {
        return paymentConfig.getStripe().getPublishableKey();
    }
}
