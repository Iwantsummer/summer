# 结算支付模块 - 后端开发笔记

## 概述
订单创建、库存扣减、购物车清空、PayPal/Stripe 支付回调处理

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

    <!-- PayPal SDK -->
    <dependency>
        <groupId>com.paypal.http</groupId>
        <artifactId>paypal-http-java</artifactId>
        <version>1.0.0</version>
    </dependency>

    <!-- Stripe -->
    <dependency>
        <groupId>com.stripe</groupId>
        <artifactId>stripe-java</artifactId>
        <version>24.0.0</version>
    </dependency>
</dependencies>
```

## 数据表

### orders 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_no | VARCHAR(50) | 订单号（唯一） |
| user_id | BIGINT | 用户ID |
| status | ENUM | 状态：pending/paid/shipped/completed/cancelled |
| total_amount | DECIMAL(10,2) | 总金额 |
| shipping_address | TEXT | 收货地址(JSON) |
| tracking_number | VARCHAR(100) | 物流单号 |
| payment_method | ENUM | 支付方式：paypal/stripe |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### order_items 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_id | BIGINT | 订单ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |
| price | DECIMAL(10,2) | 购买单价 |

## API 接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/orders | 创建订单 | 用户 |
| POST | /api/orders/paypal/callback | PayPal 回调 | 公开 |
| POST | /api/orders/stripe/pay | Stripe 支付 | 用户 |

## 对接第三方：PayPal

### 流程图
```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│  用户   │────▶│ 前端    │────▶│ 后端    │────▶│ PayPal  │
│  支付   │     │        │     │ 创建订单│     │  服务器 │
└─────────┘     └─────────┘     └─────────┘     └─────────┘
                                  │                │
                                  │  1. 创建订单  │
                                  │──────────────▶│
                                  │                │
                                  │  2. 返回 orderId │
                                  │◀───────────────│
                                  │                │
                                  │  3. 用户授权   │
                                  │◀───────────────│
                                  │                │
                                  │  4. captureId  │
                                  │───────────────▶│
                                  │                │
                                  │  5. 验证并更新 │
                                  │  订单状态      │
```

### 实现
```java
// PayPalConfig.java
@Configuration
public class PayPalConfig {
    @Value("${paypal.client-id}")
    private String clientId;

    @Value("${paypal.client-secret}")
    private String clientSecret;

    @Value("${paypal.mode}")
    private String mode; // sandbox / live

    @Bean
    public PayPalHTTPClient payPalHTTPClient() {
        PayPalEnvironment environment = new PayPalEnvironment.Sandbox(clientId, clientSecret);
        return new PayPalHTTPClient(environment);
    }
}

// PayPalService.java
@Service
public class PayPalService {

    @Autowired
    private PayPalHTTPClient payPalClient;

    public String createOrder(BigDecimal amount, String currency) {
        OrdersCreateRequest request = new OrdersCreateRequest();
        request.prefer("return=representation");
        request.requestBody(new OrderRequest()
            .breakdown(new AmountDetails().total(amount.toString()).currency(currency))
            .purchaseUnits(List.of(new PurchaseUnitRequest()
                .amount(new AmountWithBreakdown().currencyCode(currency)
                    .value(amount.toString())))));

        HttpResponse<Order> response = payPalClient.execute(request);
        return response.result().id();
    }

    public boolean captureOrder(String orderId) {
        OrdersCaptureRequest request = new OrdersCaptureRequest(orderId);
        HttpResponse<Order> response = payPalClient.execute(request);
        return response.result().status().equals("COMPLETED");
    }
}
```

## 对接第三方：Stripe

### 流程图
```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│  用户   │────▶│ 前端    │────▶│ 后端    │────▶│ Stripe  │
│  支付   │     │ Stripe.js│    │        │     │  服务器 │
└─────────┘     └─────────┘     └─────────┘     └─────────┘
                                  │                │
                                  │  1. 创建支付   │
                                  │──────────────▶│
                                  │                │
                                  │  2. 支付成功   │
                                  │◀───────────────│
                                  │                │
                                  │  3. 更新订单   │
                                  │  状态          │
```

### 实现
```java
// StripeConfig.java
@Configuration
public class StripeConfig {
    @Value("${stripe.secret-key}")
    private String secretKey;

    @Bean
    public Stripe stripe() {
        return Stripe.apiKey(secretKey);
    }
}

// PaymentService.java
@Service
public class PaymentService {

    @Autowired
    private Stripe stripe;

    public PaymentIntent createPaymentIntent(BigDecimal amount, String currency, String token) {
        Map<String, Object> params = new HashMap<>();
        params.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue()); // 转成分
        params.put("currency", currency.toLowerCase());
        params.put("payment_method", token);

        return PaymentIntent.create(params);
    }
}
```

## 关键业务：创建订单流程

```
┌──────────────────────────────────────────┐
│           创建订单流程                     │
├──────────────────────────────────────────┤
│ 1. 验证地址是否存在且属于当前用户           │
│ 2. 验证购物车是否有商品                    │
│ 3. 扣减库存（检查库存是否充足）            │
│ 4. 创建订单记录（status=pending）         │
│ 5. 创建订单项记录                         │
│ 6. 清空用户购物车                         │
│ 7. 返回订单信息给前端                     │
└──────────────────────────────────────────┘
```

### 实现
```java
@Transactional
public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
    // 1. 验证地址
    Address address = addressRepository.findById(request.getAddressId())
        .orElseThrow(() -> new BusinessException("地址不存在"));

    // 2. 获取购物车
    Cart cart = cartRepository.findByUserId(userId)
        .orElseThrow(() -> new BusinessException("购物车为空"));
    List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

    if (cartItems.isEmpty()) {
        throw new BusinessException("购物车为空");
    }

    // 3. 扣减库存
    for (CartItem item : cartItems) {
        Product product = item.getProduct();
        if (product.getStock() < item.getQuantity()) {
            throw new BusinessException("库存不足: " + product.getName());
        }
        product.setStock(product.getStock() - item.getQuantity());
        productRepository.save(product);
    }

    // 4. 计算总金额
    BigDecimal totalAmount = cartItems.stream()
        .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    // 5. 创建订单
    Order order = new Order();
    order.setOrderNo(generateOrderNo());
    order.setUserId(userId);
    order.setStatus(OrderStatus.PENDING);
    order.setTotalAmount(totalAmount);
    order.setShippingAddress(toJson(address));
    order.setPaymentMethod(request.getPaymentMethod());
    order = orderRepository.save(order);

    // 6. 创建订单项
    for (CartItem item : cartItems) {
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProductId(item.getProductId());
        orderItem.setQuantity(item.getQuantity());
        orderItem.setPrice(item.getProduct().getPrice());
        orderItemRepository.save(orderItem);
    }

    // 7. 清空购物车
    cartItemRepository.deleteByCartId(cart.getId());

    return OrderResponse.fromEntity(order);
}
```

## DTO 设计

### CreateOrderRequest
```java
public class CreateOrderRequest {
    @NotNull
    private Long addressId;

    @NotNull
    private String paymentMethod; // "paypal" 或 "stripe"

    private String stripeToken; // Stripe 支付时需要
}
```

### OrderResponse
```java
public class OrderResponse {
    private Long id;
    private String orderNo;
    private String status;
    private BigDecimal totalAmount;
    private AddressResponse shippingAddress;
    private String paymentMethod;
    private LocalDateTime createdAt;
}
```

## 状态
- [ ] 待开发
