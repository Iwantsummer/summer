package com.vapeshop.dto;

import java.math.BigDecimal;

public class PaymentResponse {
    private Long orderId;
    private String paymentMethod;
    private PaymentInfo paymentInfo;

    public static class PaymentInfo {
        // Alipay
        private String formHtml;

        // PayPal
        private String approvalUrl;

        // Stripe
        private String clientSecret;
        private String publishableKey;

        public String getFormHtml() { return formHtml; }
        public void setFormHtml(String formHtml) { this.formHtml = formHtml; }
        public String getApprovalUrl() { return approvalUrl; }
        public void setApprovalUrl(String approvalUrl) { this.approvalUrl = approvalUrl; }
        public String getClientSecret() { return clientSecret; }
        public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
        public String getPublishableKey() { return publishableKey; }
        public void setPublishableKey(String publishableKey) { this.publishableKey = publishableKey; }
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public PaymentInfo getPaymentInfo() { return paymentInfo; }
    public void setPaymentInfo(PaymentInfo paymentInfo) { this.paymentInfo = paymentInfo; }
}
