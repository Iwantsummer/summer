package com.vapeshop.controller;

import com.vapeshop.dto.ApiResponse;
import com.vapeshop.dto.OrderRequest;
import com.vapeshop.dto.OrderResponse;
import com.vapeshop.entity.User;
import com.vapeshop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 创建订单
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody OrderRequest request) {
        OrderResponse order = orderService.createOrder(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    /**
     * 获取我的订单列表
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        Page<OrderResponse> orders = orderService.getUserOrders(user.getId(), status,
            PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        OrderResponse order = orderService.getOrderByIdForUser(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    /**
     * 获取物流追踪
     */
    @GetMapping("/{id}/tracking")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTracking(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        Map<String, Object> tracking = orderService.getTrackingInfo(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(tracking));
    }
}
