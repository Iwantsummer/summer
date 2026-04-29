package com.vapeshop.controller;

import com.vapeshop.dto.ApiResponse;
import com.vapeshop.dto.OrderResponse;
import com.vapeshop.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<OrderResponse> orders = orderService.getAdminOrders(status, keyword,
            PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        OrderResponse order = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        orderService.updateOrderStatus(id, body.get("status"));
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PatchMapping("/{id}/ship")
    public ResponseEntity<ApiResponse<Void>> shipOrder(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        orderService.shipOrder(id, body.get("trackingNumber"));
        return ResponseEntity.ok(ApiResponse.success());
    }
}
