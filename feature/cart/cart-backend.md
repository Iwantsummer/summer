# 购物车模块 - 后端开发笔记

## 概述
购物车数据管理，关联用户，支持添加/更新/删除/清空操作

## 引用依赖

```xml
<!-- pom.xml -->
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
</dependencies>
```

## 数据表

### carts 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID（唯一） |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### cart_items 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| cart_id | BIGINT | 购物车ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |

## API 接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/cart | 获取购物车 | 用户 |
| POST | /api/cart | 添加商品 | 用户 |
| PUT | /api/cart/{itemId} | 更新数量 | 用户 |
| DELETE | /api/cart/{itemId} | 删除商品 | 用户 |
| DELETE | /api/cart | 清空购物车 | 用户 |

## 关键业务：购物车操作

### 获取购物车
```java
// CartController.java
@GetMapping
public ApiResponse<CartResponse> getCart(@AuthenticationPrincipal User user) {
    CartResponse cart = cartService.getOrCreateCart(user);
    return ApiResponse.success(cart);
}
```

### 添加商品到购物车
```java
// 逻辑：
// 1. 如果用户没有购物车，先创建
// 2. 检查商品是否已在购物车
//    - 已在：增加数量
//    - 不在：新增购物车项

@Transactional
public CartResponse addItem(Long userId, AddCartRequest request) {
    Cart cart = cartRepository.findByUserId(userId)
        .orElseGet(() -> createCart(userId));

    Optional<CartItem> existingItem = cartItemRepository
        .findByCartIdAndProductId(cart.getId(), request.getProductId());

    if (existingItem.isPresent()) {
        // 已存在，增加数量
        CartItem item = existingItem.get();
        item.setQuantity(item.getQuantity() + request.getQuantity());
        cartItemRepository.save(item);
    } else {
        // 新增
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProductId(request.getProductId());
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
    }

    return getCartResponse(cart.getId());
}
```

### 下单时清空购物车
```java
// OrderService.java
@Transactional
public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
    // 1. 扣减库存
    deductStock(request.getCartItems());

    // 2. 创建订单
    Order order = createOrderEntity(userId, request);

    // 3. 清空购物车
    cartRepository.findByUserId(userId)
        .ifPresent(cart -> cartItemRepository.deleteByCartId(cart.getId()));

    return OrderResponse.fromEntity(order);
}
```

## DTO 设计

### AddCartRequest
```java
public class AddCartRequest {
    @NotNull
    private Long productId;

    @NotNull @Min(1)
    private Integer quantity;
}
```

### CartResponse
```java
public class CartResponse {
    private Long id;
    private List<CartItemResponse> items;
    private BigDecimal totalAmount;

    public static class CartItemResponse {
        private Long productId;
        private String name;
        private String imageUrl;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
```

## 状态
- [ ] 待开发
