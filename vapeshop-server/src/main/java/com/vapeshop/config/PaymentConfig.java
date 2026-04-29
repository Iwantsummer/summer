package com.vapeshop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "payment")
public class PaymentConfig {

    private AlipayConfig alipay = new AlipayConfig();
    private PaypalConfig paypal = new PaypalConfig();
    private StripeConfig stripe = new StripeConfig();

    public static class AlipayConfig {
        private boolean enabled = true;
        private String appId;
        private String merchantPrivateKey;
        private String alipayPublicKey;
        private String signType = "RSA2";
        private String returnUrl;
        private String notifyUrl;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getAppId() { return appId; }
        public void setAppId(String appId) { this.appId = appId; }
        public String getMerchantPrivateKey() { return merchantPrivateKey; }
        public void setMerchantPrivateKey(String merchantPrivateKey) { this.merchantPrivateKey = merchantPrivateKey; }
        public String getAlipayPublicKey() { return alipayPublicKey; }
        public void setAlipayPublicKey(String alipayPublicKey) { this.alipayPublicKey = alipayPublicKey; }
        public String getSignType() { return signType; }
        public void setSignType(String signType) { this.signType = signType; }
        public String getReturnUrl() { return returnUrl; }
        public void setReturnUrl(String returnUrl) { this.returnUrl = returnUrl; }
        public String getNotifyUrl() { return notifyUrl; }
        public void setNotifyUrl(String notifyUrl) { this.notifyUrl = notifyUrl; }
    }

    public static class PaypalConfig {
        private boolean enabled = true;
        private String clientId;
        private String clientSecret;
        private String mode = "sandbox";
        private String returnUrl;
        private String cancelUrl;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
        public String getClientSecret() { return clientSecret; }
        public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
        public String getReturnUrl() { return returnUrl; }
        public void setReturnUrl(String returnUrl) { this.returnUrl = returnUrl; }
        public String getCancelUrl() { return cancelUrl; }
        public void setCancelUrl(String cancelUrl) { this.cancelUrl = cancelUrl; }
    }

    public static class StripeConfig {
        private boolean enabled = true;
        private String secretKey;
        private String publishableKey;
        private String webhookSecret;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getSecretKey() { return secretKey; }
        public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
        public String getPublishableKey() { return publishableKey; }
        public void setPublishableKey(String publishableKey) { this.publishableKey = publishableKey; }
        public String getWebhookSecret() { return webhookSecret; }
        public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
    }

    public AlipayConfig getAlipay() { return alipay; }
    public void setAlipay(AlipayConfig alipay) { this.alipay = alipay; }
    public PaypalConfig getPaypal() { return paypal; }
    public void setPaypal(PaypalConfig paypal) { this.paypal = paypal; }
    public StripeConfig getStripe() { return stripe; }
    public void setStripe(StripeConfig stripe) { this.stripe = stripe; }
}
