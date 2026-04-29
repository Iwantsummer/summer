package com.vapeshop.exception;

public class PaymentException extends RuntimeException {
    private String paymentMethod;
    private String errorCode;

    public PaymentException(String message) {
        super(message);
    }

    public PaymentException(String message, String paymentMethod) {
        super(message);
        this.paymentMethod = paymentMethod;
    }

    public PaymentException(String message, String paymentMethod, String errorCode) {
        super(message);
        this.paymentMethod = paymentMethod;
        this.errorCode = errorCode;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
