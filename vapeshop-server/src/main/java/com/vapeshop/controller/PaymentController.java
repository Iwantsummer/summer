package com.vapeshop.controller;

import com.vapeshop.config.PaymentConfig;
import com.vapeshop.dto.ApiResponse;
import com.vapeshop.dto.PaymentRequest;
import com.vapeshop.dto.PaymentResponse;
import com.vapeshop.dto.PaymentStatusResponse;
import com.vapeshop.exception.PaymentException;
import com.vapeshop.service.impl.PaymentServiceImpl;
import com.vapeshop.service.impl.StripeServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentServiceImpl paymentService;
    private final StripeServiceImpl stripeService;
    private final PaymentConfig paymentConfig;

    public PaymentController(PaymentServiceImpl paymentService,
                            StripeServiceImpl stripeService,
                            PaymentConfig paymentConfig) {
        this.paymentService = paymentService;
        this.stripeService = stripeService;
        this.paymentConfig = paymentConfig;
    }

    /**
     * 创建支付
     */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication) {

        PaymentResponse response = paymentService.createPayment(
            request.getOrderId(),
            request.getPaymentMethod()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentStatusResponse>> getPaymentStatus(
            @PathVariable Long orderId,
            Authentication authentication) {

        PaymentStatusResponse response = paymentService.getPaymentStatus(orderId);
        if (response == null) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * PayPal - 支付捕获
     */
    @PostMapping("/paypal/capture")
    public ResponseEntity<ApiResponse<Void>> capturePaypalPayment(
            @RequestParam Long orderId,
            @RequestParam String paypalOrderId,
            Authentication authentication) {

        paymentService.capturePaypalPayment(orderId, paypalOrderId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * Stripe - 确认支付
     */
    @PostMapping("/stripe/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmStripePayment(
            @RequestParam Long orderId,
            @RequestParam String paymentIntentId,
            Authentication authentication) {

        paymentService.confirmStripePayment(orderId, paymentIntentId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * Stripe - Webhook
     */
    @PostMapping("/stripe/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sig) {

        try {
            stripeService.handleWebhookEvent(payload, sig);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("error: " + e.getMessage());
        }
    }

    /**
     * PayPal - 同步回调
     */
    @GetMapping("/paypal/return")
    public void handlePaypalReturn(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        Map<String, String> params = getRequestParams(request);
        paymentService.handleReturn("paypal", params);

        String orderId = params.get("orderId");
        response.sendRedirect(paymentConfig.getPaypal().getReturnUrl() +
            "?orderId=" + orderId + "&status=success");
    }

    /**
     * PayPal - Webhook
     */
    @PostMapping("/paypal/webhook")
    public ResponseEntity<String> handlePaypalWebhook(
            @RequestBody String payload,
            @RequestHeader("Paypal-Transmission-Sig") String sig,
            @RequestHeader("Paypal-Transmission-Id") String transmissionId) {

        try {
            // Verify webhook signature and handle event
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("error: " + e.getMessage());
        }
    }

    /**
     * 获取请求参数
     */
    private Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();

        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = values != null && values.length > 0 ? values[0] : "";
            params.put(name, valueStr);
        }

        return params;
    }
}
