package com.vapeshop.exception;

/**
 * 业务异常基类
 *
 * 用于处理可预见的业务逻辑错误，如：
 * - 用户不存在
 * - 邮箱已被注册
 * - 密码错误
 * - 资源不存在
 * - 库存不足
 * - 订单状态不允许操作
 */
public class BusinessException extends RuntimeException {

    private final String errorCode;

    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
    }

    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "BUSINESS_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
