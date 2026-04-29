package com.vapeshop.service;

import com.vapeshop.dto.PaymentResponse;
import com.vapeshop.entity.Order;

public interface PaymentStrategy {
    /**
     * 获取支付方式标识
     */
    String getPaymentMethod();

    /**
     * 创建支付
     * @param order 订单
     * @return 支付响应信息
     */
    PaymentResponse.PaymentInfo createPayment(Order order);

    /**
     * 处理同步回调
     * @param params 回调参数
     * @return 是否成功
     */
    boolean handleReturn(java.util.Map<String, String> params);

    /**
     * 处理异步通知
     * @param params 通知参数
     * @return 是否成功
     */
    boolean handleNotify(java.util.Map<String, String> params);
}
