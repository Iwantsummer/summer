package com.vapeshop.controller;

import com.vapeshop.dto.ApiResponse;
import com.vapeshop.dto.ProductDetailResponse;
import com.vapeshop.dto.ProductListResponse;
import com.vapeshop.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 获取商品列表（用户端）
     * 只返回上架商品，支持分页、分类筛选、关键词搜索
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductListResponse>>> getProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<ProductListResponse> products = productService.getProducts(
            category, keyword, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 获取商品详情（用户端）
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductById(@PathVariable Long id) {
        ProductDetailResponse product = productService.getProductDetailById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }
}
