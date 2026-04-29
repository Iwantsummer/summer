# 商品模块 - 后端开发笔记

## 概述
商品增删改查、上下架管理、分类管理

## 引用依赖

```xml
<!-- pom.xml -->
<dependencies>
    <!-- Spring Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- MySQL -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>

    <!-- Bean Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
</dependencies>
```

## 数据表

### products 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(255) | 商品名称 |
| description | TEXT | 商品描述 |
| price | DECIMAL(10,2) | 价格 |
| category | ENUM | 分类：pods/devices/accessories/ejuice |
| image_url | VARCHAR(500) | 图片URL |
| stock | INT | 库存 |
| is_active | BOOLEAN | 是否上架 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## API 接口

### 用户端（公开）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/products | 商品列表（分页+分类筛选+关键词搜索） |
| GET | /api/products/{id} | 商品详情 |
| GET | /api/categories | 分类列表 |

### 管理端（需管理员权限）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/admin/products | 商品列表 |
| POST | /api/admin/products | 创建商品 |
| PUT | /api/admin/products/{id} | 更新商品 |
| PATCH | /api/admin/products/{id}/status | 切换上下架 |
| DELETE | /api/admin/products/{id} | 删除商品（软删除） |

## 关键业务：商品查询

### 用户端商品列表（分页+筛选）
```java
// ProductController.java
@GetMapping
public ApiResponse<Page<ProductResponse>> getProducts(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(required = false) String category,
    @RequestParam(required = false) String keyword
) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Product> products = productService.findAll(pageable, category, keyword);
    return ApiResponse.success(products.map(ProductResponse::fromEntity));
}
```

### 筛选逻辑
```java
// ProductService.java
public Page<Product> findAll(Pageable pageable, String category, String keyword) {
    Specification<Product> spec = Specification.where(null);

    // 只查询上架商品
    spec = spec.and((root, query, cb) ->
        cb.equal(root.get("isActive"), true));

    // 分类筛选
    if (category != null && !category.isEmpty()) {
        spec = spec.and((root, query, cb) ->
            cb.equal(root.get("category"), category));
    }

    // 关键词搜索（名称或描述）
    if (keyword != null && !keyword.isEmpty()) {
        spec = spec.and((root, query, cb) ->
            cb.or(
                cb.like(root.get("name"), "%" + keyword + "%"),
                cb.like(root.get("description"), "%" + keyword + "%")
            ));
    }

    return productRepository.findAll(spec, pageable);
}
```

## 关键业务：库存扣减

### 下单时扣减库存
```java
@Transactional
public void deductStock(List<CartItemDto> items) {
    for (CartItemDto item : items) {
        Product product = productRepository.findById(item.getProductId())
            .orElseThrow(() -> new BusinessException("商品不存在"));

        if (product.getStock() < item.getQuantity()) {
            throw new BusinessException("库存不足: " + product.getName());
        }

        product.setStock(product.getStock() - item.getQuantity());
        productRepository.save(product);
    }
}
```

## DTO 设计

### ProductResponse
```java
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private String imageUrl;
    private Integer stock;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
```

### ProductRequest（管理端创建/更新）
```java
public class ProductRequest {
    @NotBlank
    private String name;

    private String description;

    @NotNull @Positive
    private BigDecimal price;

    @NotNull
    private String category;

    private String imageUrl;

    @NotNull @Min(0)
    private Integer stock;

    private Boolean isActive;
}
```

## 状态
- [ ] 待开发
