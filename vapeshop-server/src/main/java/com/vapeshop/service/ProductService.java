package com.vapeshop.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vapeshop.dto.CategoryResponse;
import com.vapeshop.dto.ProductDetailResponse;
import com.vapeshop.dto.ProductListResponse;
import com.vapeshop.dto.ProductRequest;
import com.vapeshop.dto.ProductResponse;
import com.vapeshop.entity.Product;
import com.vapeshop.exception.BusinessException;
import com.vapeshop.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductService {

    // 合法的分类列表
    private static final List<String> VALID_CATEGORIES = Arrays.asList(
        "pods", "devices", "accessories", "ejuice"
    );

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * 获取商品列表（用户端）- 只返回上架商品，使用精简版 DTO
     */
    public Page<ProductListResponse> getProducts(String category, String keyword, Pageable pageable) {
        Page<Product> products;
        if (keyword != null && !keyword.isBlank()) {
            products = productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(keyword, pageable);
        } else if (category != null && !category.isBlank()) {
            products = productRepository.findByCategoryAndIsActiveTrue(category, pageable);
        } else {
            products = productRepository.findByIsActiveTrue(pageable);
        }
        return products.map(ProductListResponse::fromEntity);
    }

    /**
     * 获取商品详情（用户端）- 只返回上架商品，使用完整版 DTO
     */
    public ProductDetailResponse getProductDetailById(Long id) {
        Product product = productRepository.findById(id)
            .filter(p -> p.getIsActive())
            .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Product not found"));
        return ProductDetailResponse.fromEntity(product);
    }

    /**
     * 获取商品实体（内部使用）
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Product not found"));
    }

    /**
     * 获取分类列表
     */
    public List<CategoryResponse> getCategories() {
        return VALID_CATEGORIES.stream()
            .map(this::getCategoryName)
            .collect(Collectors.toList());
    }

    private CategoryResponse getCategoryName(String key) {
        String name;
        switch (key) {
            case "pods": name = "烟弹"; break;
            case "devices": name = "烟杆"; break;
            case "accessories": name = "配件"; break;
            case "ejuice": name = "烟油"; break;
            default: name = key;
        }
        return new CategoryResponse(key, name);
    }

    /**
     * 校验分类是否合法
     */
    private void validateCategory(String category) {
        if (category == null || !VALID_CATEGORIES.contains(category)) {
            throw new BusinessException("INVALID_CATEGORY",
                "Invalid category. Must be one of: " + VALID_CATEGORIES);
        }
    }

    private String listToJson(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            throw new BusinessException("INVALID_FORMAT", "Failed to serialize list to JSON");
        }
    }

    private String mapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new BusinessException("INVALID_FORMAT", "Failed to serialize map to JSON");
        }
    }

    /**
     * 创建商品（管理端）
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        // 校验分类
        validateCategory(request.getCategory());

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setDetailDescription(request.getDetailDescription());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        product.setImages(listToJson(request.getImages()));
        product.setSpecs(mapToJson(request.getSpecs()));
        product.setSku(request.getSku());
        product.setBrand(request.getBrand());
        product.setFlavors(listToJson(request.getFlavors()));
        product.setStock(request.getStock());
        product.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        Product saved = productRepository.save(product);
        return ProductResponse.fromEntity(saved);
    }

    /**
     * 更新商品（管理端）
     */
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);

        // 校验分类
        if (request.getCategory() != null) {
            validateCategory(request.getCategory());
            product.setCategory(request.getCategory());
        }

        // 更新传入的字段
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getDetailDescription() != null) {
            product.setDetailDescription(request.getDetailDescription());
        }
        if (request.getPrice() != null) {
            if (request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("INVALID_PRICE", "Price must be positive");
            }
            product.setPrice(request.getPrice());
        }
        if (request.getOriginalPrice() != null) {
            product.setOriginalPrice(request.getOriginalPrice());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        if (request.getImages() != null) {
            product.setImages(listToJson(request.getImages()));
        }
        if (request.getSpecs() != null) {
            product.setSpecs(mapToJson(request.getSpecs()));
        }
        if (request.getSku() != null) {
            product.setSku(request.getSku());
        }
        if (request.getBrand() != null) {
            product.setBrand(request.getBrand());
        }
        if (request.getFlavors() != null) {
            product.setFlavors(listToJson(request.getFlavors()));
        }
        if (request.getStock() != null) {
            if (request.getStock() < 0) {
                throw new BusinessException("INVALID_STOCK", "Stock cannot be negative");
            }
            product.setStock(request.getStock());
        }
        if (request.getIsActive() != null) {
            product.setIsActive(request.getIsActive());
        }

        Product saved = productRepository.save(product);
        return ProductResponse.fromEntity(saved);
    }

    /**
     * 切换上下架状态
     */
    @Transactional
    public void toggleProductStatus(Long id) {
        Product product = getProductById(id);
        product.setIsActive(!product.getIsActive());
        productRepository.save(product);
    }

    /**
     * 删除商品（软删除）
     */
    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setIsActive(false);
        productRepository.save(product);
    }

    /**
     * 获取商品列表（管理端）
     * @param status 筛选状态: active(上架), inactive(下架), all(全部)
     */
    public Page<ProductResponse> getAdminProducts(String category, String keyword, String status, Pageable pageable) {
        Specification<Product> spec = Specification.where((root, query, cb) -> cb.conjunction());

        // 状态筛选
        if ("active".equals(status)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("isActive"), true));
        } else if ("inactive".equals(status)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("isActive"), false));
        }
        // "all" 不做状态筛选

        if (keyword != null && !keyword.isBlank()) {
            spec = spec.and((root, query, cb) ->
                cb.or(
                    cb.like(root.get("name"), "%" + keyword + "%"),
                    cb.like(root.get("description"), "%" + keyword + "%")
                ));
        }
        if (category != null && !category.isBlank()) {
            spec = spec.and((root, query, cb) ->
                cb.equal(root.get("category"), category));
        }

        return productRepository.findAll(spec, pageable).map(ProductResponse::fromEntity);
    }

    /**
     * 库存扣减（下单时调用）
     * @param items 订单商品列表，每项包含 productId 和 quantity
     */
    @Transactional
    public void deductStock(List<StockItem> items) {
        for (StockItem item : items) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND",
                    "Product not found: " + item.getProductId()));

            if (!product.getIsActive()) {
                throw new BusinessException("PRODUCT_INACTIVE",
                    "Product is not active: " + product.getName());
            }

            if (product.getStock() < item.getQuantity()) {
                throw new BusinessException("INSUFFICIENT_STOCK",
                    "Insufficient stock for: " + product.getName() +
                    ". Available: " + product.getStock() + ", Requested: " + item.getQuantity());
            }

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }
    }

    /**
     * 库存恢复（订单取消时调用）
     */
    @Transactional
    public void restoreStock(List<StockItem> items) {
        for (StockItem item : items) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND",
                    "Product not found: " + item.getProductId()));

            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }
    }

    /**
     * 库存扣减项
     */
    public static class StockItem {
        private Long productId;
        private Integer quantity;

        public StockItem() {}

        public StockItem(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}
