# 订单模块 - 后端开发笔记

## 概述
用户订单查询、管理员订单管理、状态更新、物流追踪查询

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

    <!-- 物流追踪 API（如 17TRACK） -->
    <dependency>
        <groupId>com.squareup.okhttp3</groupId>
        <artifactId>okhttp</artifactId>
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

### 用户端
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/orders/my | 我的订单列表 | 用户 |
| GET | /api/orders/{id} | 订单详情 | 用户 |
| GET | /api/orders/{id}/tracking | 物流追踪 | 用户 |

### 管理端
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/admin/orders | 订单列表 | 管理员 |
| PATCH | /api/admin/orders/{id}/status | 更新状态 | 管理员 |
| PATCH | /api/admin/orders/{id}/ship | 发货（填物流号） | 管理员 |

## 关键业务：订单状态流转

### 状态图
```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│ pending │────▶│  paid  │────▶│ shipped │────▶│completed│
│ (待付款)│     │(已付款) │     │(已发货) │     │(已完成) │
└─────────┘     └─────────┘     └─────────┘     └─────────┘
     │               │               │
     │               │               │
     ▼               ▼               ▼
┌─────────┐     ┌─────────┐     ┌─────────┐
│cancelled│     │cancelled│     │cancelled│
│(已取消) │     │(已取消) │     │(已取消) │
└─────────┘     └─────────┘     └─────────┘
```

### 状态更新规则
```java
// 只有 pending -> paid
// 只有 paid -> shipped
// 只有 shipped -> completed
// pending/paid/shipped -> cancelled
```

## 关键业务：物流追踪

### 对接 17TRACK 流程
```
1. 管理员填写物流单号，标记订单为已发货
2. 用户查看订单时，调用 /api/orders/{id}/tracking
3. 后端调用 17TRACK API 获取物流信息
4. 返回物流时间线给前端
```

### 实现
```java
// TrackingService.java
@Service
public class TrackingService {

    @Value("${17track.api-key}")
    private String apiKey;

    public TrackingResponse getTracking(String trackingNumber) {
        // 调用 17TRACK API
        String url = "https://api.17track.com/v2/package";

        HttpClient client = HttpClient.newHttpClient();
        String body = String.format("""
            {
                "api_key": "%s",
                "tracking_number": "%s"
            }
            """, apiKey, trackingNumber);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .header("Content-Type", "application/json")
            .build();

        HttpResponse<String> response = client.send(request,
            HttpResponse.BodyHandlers.ofString());

        return parseTrackingResponse(response.body());
    }
}
```

## 关键业务：管理员发货

### 流程
```
1. 管理员选择订单，填写物流单号
2. 点击发货按钮
3. 后端更新订单状态为 shipped，保存物流单号
4. 返回成功
```

### 实现
```java
// AdminOrderController.java
@PatchMapping("/{id}/ship")
public ApiResponse<Void> shipOrder(
    @PathVariable Long id,
    @RequestBody ShipRequest request
) {
    orderService.shipOrder(id, request.getTrackingNumber());
    return ApiResponse.success();
}

// OrderService.java
@Transactional
public void shipOrder(Long orderId, String trackingNumber) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new BusinessException("订单不存在"));

    if (order.getStatus() != OrderStatus.PAID) {
        throw new BusinessException("只有已付款的订单才能发货");
    }

    order.setStatus(OrderStatus.SHIPPED);
    order.setTrackingNumber(trackingNumber);
    orderRepository.save(order);
}
```

## DTO 设计

### OrderResponse
```java
public class OrderResponse {
    private Long id;
    private String orderNo;
    private String status;
    private BigDecimal totalAmount;
    private AddressResponse shippingAddress;
    private String trackingNumber;
    private String paymentMethod;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
}

public class OrderItemResponse {
    private Long productId;
    private String productName;
    private String imageUrl;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
```

### ShipRequest
```java
public class ShipRequest {
    @NotBlank
    private String trackingNumber;
}
```

### TrackingResponse
```java
public class TrackingResponse {
    private String trackingNumber;
    private String status;
    private List<TrackingEvent> events;

    public static class TrackingEvent {
        private String status;
        private String time;
        private String location;
    }
}
```

## 状态
- [ ] 待开发
