package com.vapeshop.controller;

import com.vapeshop.dto.AddressRequest;
import com.vapeshop.dto.AddressResponse;
import com.vapeshop.dto.ApiResponse;
import com.vapeshop.entity.User;
import com.vapeshop.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    /**
     * 获取地址列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(@AuthenticationPrincipal User user) {
        List<AddressResponse> addresses = addressService.getAddresses(user.getId());
        return ResponseEntity.ok(ApiResponse.success(addresses));
    }

    /**
     * 新增地址
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddressRequest request) {
        AddressResponse address = addressService.createAddress(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(address));
    }

    /**
     * 更新地址
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        AddressResponse address = addressService.updateAddress(user.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(address));
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        addressService.deleteAddress(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/{id}/default")
    public ResponseEntity<ApiResponse<Void>> setDefaultAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        addressService.setDefaultAddress(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
