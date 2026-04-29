package com.vapeshop.dto;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vapeshop.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品详情响应 DTO（完整版，用于详情页）
 */
public class ProductDetailResponse {

    private Long id;
    private String name;
    private String description;
    private String detailDescription;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String category;
    private String imageUrl;
    private List<String> images;
    private Integer stock;
    private Boolean isActive;
    private String sku;
    private String brand;
    private List<String> flavors;
    private Map<String, Object> specs;
    private LocalDateTime createdAt;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public ProductDetailResponse() {}

    // 从 Entity 转换
    public static ProductDetailResponse fromEntity(Product product) {
        ProductDetailResponse response = new ProductDetailResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setDetailDescription(product.getDetailDescription());
        response.setPrice(product.getPrice());
        response.setOriginalPrice(product.getOriginalPrice());
        response.setCategory(product.getCategory());
        response.setImageUrl(product.getImageUrl());
        response.setStock(product.getStock());
        response.setIsActive(product.getIsActive());
        response.setSku(product.getSku());
        response.setBrand(product.getBrand());
        response.setCreatedAt(product.getCreatedAt());

        // 解析 images JSON
        if (product.getImages() != null && !product.getImages().isBlank()) {
            try {
                response.setImages(objectMapper.readValue(product.getImages(),
                    new TypeReference<List<String>>() {}));
            } catch (Exception e) {
                response.setImages(new ArrayList<>());
            }
        } else {
            response.setImages(new ArrayList<>());
        }

        // 解析 specs JSON
        if (product.getSpecs() != null && !product.getSpecs().isBlank()) {
            try {
                response.setSpecs(objectMapper.readValue(product.getSpecs(),
                    new TypeReference<Map<String, Object>>() {}));
            } catch (Exception e) {
                response.setSpecs(new HashMap<>());
            }
        } else {
            response.setSpecs(new HashMap<>());
        }

        // 解析 flavors JSON
        if (product.getFlavors() != null && !product.getFlavors().isBlank()) {
            try {
                response.setFlavors(objectMapper.readValue(product.getFlavors(),
                    new TypeReference<List<String>>() {}));
            } catch (Exception e) {
                response.setFlavors(new ArrayList<String>());
            }
        } else {
            response.setFlavors(new ArrayList<>());
        }

        return response;
    }

    // Getter/Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public List<String> getFlavors() { return flavors; }
    public void setFlavors(List<String> flavors) { this.flavors = flavors; }
    public Map<String, Object> getSpecs() { return specs; }
    public void setSpecs(Map<String, Object> specs) { this.specs = specs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public String getDetailDescription() { return detailDescription; }
    public void setDetailDescription(String detailDescription) { this.detailDescription = detailDescription; }
}
