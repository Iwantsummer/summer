package com.vapeshop.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

@Service
public class PaypalServiceImpl implements PaymentStrategy {

    private final PaymentConfig paymentConfig;
    private final OrderRepository orderRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public PaypalServiceImpl(PaymentConfig paymentConfig,
                            OrderRepository orderRepository,
                            PaymentTransactionRepository transactionRepository) {
        this.paymentConfig = paymentConfig;
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String getPaymentMethod() {
        return "paypal";
    }

    @Override
    public PaymentResponse.PaymentInfo createPayment(Order order) {
        PaymentConfig.PaypalConfig paypalConfig = paymentConfig.getPaypal();
        if (!paypalConfig.isEnabled()) {
            throw new PaymentException("PayPal is not enabled", "paypal");
        }

        try {
            // Create payment transaction record
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setOrderId(order.getId());
            transaction.setPaymentMethod("paypal");
            transaction.setAmount(order.getTotalAmount());
            transaction.setCurrency("USD");
            transaction.setStatus(PaymentStatus.PENDING.name());
            transactionRepository.save(transaction);

            // Get access token
            String accessToken = getAccessToken(paypalConfig);

            // Create PayPal order
            String orderJson = buildCreateOrderRequest(order);
            String approvalUrl = createPayPalOrder(accessToken, order, paypalConfig, transaction);

            PaymentResponse.PaymentInfo info = new PaymentResponse.PaymentInfo();
            info.setApprovalUrl(approvalUrl);

            return info;

        } catch (Exception e) {
            throw new PaymentException("Failed to create PayPal payment: " + e.getMessage(), "paypal", "PAYMENT_CREATE_FAILED");
        }
    }

    private String getAccessToken(PaymentConfig.PaypalConfig paypalConfig) throws Exception {
        String credentials = paypalConfig.getClientId() + ":" + paypalConfig.getClientSecret();
        String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());

        String tokenUrl = "sandbox".equals(paypalConfig.getMode())
            ? "https://api-m.sandbox.paypal.com/v1/oauth2/token"
            : "https://api-m.paypal.com/v1/oauth2/token";

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(tokenUrl))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .header("Authorization", "Basic " + encodedCredentials)
            .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode jsonNode = objectMapper.readTree(response.body());
        return jsonNode.get("access_token").asText();
    }

    private String buildCreateOrderRequest(Order order) throws Exception {
        Map<String, Object> purchaseUnit = new HashMap<>();
        purchaseUnit.put("reference_id", order.getOrderNo());
        purchaseUnit.put("amount", Map.of(
            "currency_code", "USD",
            "value", order.getTotalAmount().toString()
        ));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("intent", "CAPTURE");
        requestBody.put("purchase_units", List.of(purchaseUnit));

        return objectMapper.writeValueAsString(requestBody);
    }

    private String createPayPalOrder(String accessToken, Order order, PaymentConfig.PaypalConfig paypalConfig,
                                     PaymentTransaction transaction) throws Exception {
        String apiUrl = "sandbox".equals(paypalConfig.getMode())
            ? "https://api-m.sandbox.paypal.com/v2/checkout/orders"
            : "https://api-m.paypal.com/v2/checkout/orders";

        String requestBody = buildCreateOrderRequest(order);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(apiUrl))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + accessToken)
            .header("PayPal-Request-Id", UUID.randomUUID().toString())
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201) {
            throw new Exception("Failed to create PayPal order: " + response.body());
        }

        JsonNode jsonNode = objectMapper.readTree(response.body());
        String paypalOrderId = jsonNode.get("id").asText();
        transaction.setTransactionId(paypalOrderId);
        transaction.setRawResponse(response.body());
        transactionRepository.save(transaction);

        // Find approval URL
        String approvalUrl = null;
        for (JsonNode link : jsonNode.get("links")) {
            if ("approve".equals(link.get("rel").asText())) {
                approvalUrl = link.get("href").asText();
                break;
            }
        }

        return approvalUrl;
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
     * Capture PayPal order after user approval
     */
    public void capturePayment(String paypalOrderId, Long orderId) {
        try {
            PaymentConfig.PaypalConfig paypalConfig = paymentConfig.getPaypal();
            String accessToken = getAccessToken(paypalConfig);

            String apiUrl = "sandbox".equals(paypalConfig.getMode())
                ? "https://api-m.sandbox.paypal.com/v2/checkout/orders/" + paypalOrderId + "/capture"
                : "https://api-m.paypal.com/v2/checkout/orders/" + paypalOrderId + "/capture";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                JsonNode jsonNode = objectMapper.readTree(response.body());
                if ("COMPLETED".equals(jsonNode.get("status").asText())) {
                    PaymentTransaction transaction = transactionRepository.findByOrderId(orderId).orElse(null);
                    if (transaction != null) {
                        transaction.setTransactionId(paypalOrderId);
                        transaction.setStatus(PaymentStatus.SUCCESS.name());
                        transaction.setRawResponse(response.body());
                        transactionRepository.save(transaction);

                        Order order = orderRepository.findById(orderId).orElse(null);
                        if (order != null) {
                            order.setPaymentStatus("PAID");
                            order.setStatus("paid");
                            orderRepository.save(order);
                        }
                    }
                    return;
                }
            }

            throw new PaymentException("Failed to capture PayPal payment: " + response.body(), "paypal", "PAYMENT_CAPTURE_FAILED");

        } catch (PaymentException e) {
            throw e;
        } catch (Exception e) {
            throw new PaymentException("Failed to capture PayPal payment: " + e.getMessage(), "paypal", "PAYMENT_CAPTURE_FAILED");
        }
    }
}
