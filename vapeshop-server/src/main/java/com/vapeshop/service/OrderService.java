package com.vapeshop.service;

import com.vapeshop.dto.OrderRequest;
import com.vapeshop.dto.OrderRequest.OrderItemRequest;
import com.vapeshop.dto.OrderResponse;
import com.vapeshop.dto.OrderResponse.OrderItemResponse;
import com.vapeshop.dto.OrderResponse.ShippingAddress;
import com.vapeshop.entity.Address;
import com.vapeshop.entity.Order;
import com.vapeshop.entity.OrderItem;
import com.vapeshop.entity.Product;
import com.vapeshop.entity.User;
import com.vapeshop.exception.BusinessException;
import com.vapeshop.repository.OrderRepository;
import com.vapeshop.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AddressService addressService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                       AddressService addressService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.addressService = addressService;
    }

    @Transactional
    public OrderResponse createOrder(Long userId, OrderRequest request) {
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUser(new User());
        order.getUser().setId(userId);
        order.setStatus("pending");
        order.setPaymentMethod(request.getPaymentMethod());

        // Get shipping address - either from addressId or direct string
        if (request.getAddressId() != null) {
            Address address = addressService.getAddressById(request.getAddressId());
            if (!address.getUserId().equals(userId)) {
                throw new BusinessException("ADDRESS_NOT_FOUND", "Address not found");
            }
            order.setShippingName(address.getName());
            order.setShippingPhone(address.getPhone());
            order.setShippingCountry(address.getCountry());
            order.setShippingCity(address.getCity());
            order.setShippingDistrict(address.getDistrict());
            order.setShippingDetail(address.getDetail());
        } else if (request.getShippingAddress() != null) {
            // Legacy: direct shipping address string
            order.setShippingDetail(request.getShippingAddress());
        } else {
            throw new BusinessException("ADDRESS_REQUIRED", "Shipping address is required");
        }

        // Get items - either from request (frontend cart) or from database cart
        List<OrderItemRequest> itemRequests = request.getItems();
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new BusinessException("CART_EMPTY", "Cart is empty");
        }

        // Set order notes
        order.setOrderNotes(request.getOrderNotes());

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : itemRequests) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND",
                        "Product not found: " + itemReq.getProductId()));

            // Check stock
            if (product.getStock() < itemReq.getQuantity()) {
                throw new BusinessException("INSUFFICIENT_STOCK",
                    "Insufficient stock for: " + product.getName());
            }

            // Deduct stock
            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(BigDecimal.valueOf(itemReq.getPrice() != null ? itemReq.getPrice() : product.getPrice().doubleValue()));
            orderItem.setFlavor(itemReq.getFlavor());
            orderItem.setNotes(itemReq.getNotes());
            order.getItems().add(orderItem);

            BigDecimal itemPrice = orderItem.getPrice();
            total = total.add(itemPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalAmount(total);
        order = orderRepository.save(order);

        return toOrderResponse(order);
    }

    public Page<OrderResponse> getUserOrders(Long userId, String status, Pageable pageable) {
        Page<Order> orders;
        if (status != null && !status.isBlank()) {
            orders = orderRepository.findByUserIdAndStatus(userId, status.toUpperCase(), pageable);
        } else {
            orders = orderRepository.findByUserId(userId, pageable);
        }
        return orders.map(this::toOrderResponse);
    }

    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));
        return toOrderResponse(order);
    }

    public OrderResponse getOrderByIdForUser(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));
        if (!order.getUser().getId().equals(userId)) {
            throw new BusinessException("ACCESS_DENIED", "Access denied");
        }
        return toOrderResponse(order);
    }

    public Page<OrderResponse> getAdminOrders(String status, String keyword, Pageable pageable) {
        Page<Order> orders = orderRepository.findAllWithFilters(status, keyword, pageable);
        return orders.map(this::toAdminOrderResponse);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));

        // Validate status transition
        String currentStatus = order.getStatus();
        String newStatus = status.toUpperCase();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new BusinessException("INVALID_STATUS_TRANSITION",
                "Cannot transition from " + currentStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);
        order = orderRepository.save(order);
        return toOrderResponse(order);
    }

    @Transactional
    public OrderResponse shipOrder(Long orderId, String trackingNumber) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));

        String upperStatus = order.getStatus().toUpperCase();
        if (!"PENDING".equals(upperStatus) && !"PAID".equals(upperStatus)) {
            throw new BusinessException("INVALID_STATUS", "Only pending or paid orders can be shipped");
        }

        order.setTrackingNumber(trackingNumber);
        order.setStatus("shipped");
        order = orderRepository.save(order);
        return toOrderResponse(order);
    }

    public Map<String, Object> getTrackingInfo(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new BusinessException("ACCESS_DENIED", "Access denied");
        }

        if (order.getTrackingNumber() == null || order.getTrackingNumber().isBlank()) {
            throw new BusinessException("NOT_SHIPPED", "Order has not been shipped yet");
        }

        // Mock tracking data - in production, integrate with shipping API
        List<Map<String, Object>> events = new ArrayList<>();
        events.add(createTrackingEvent("Shipped", LocalDateTime.now().minusDays(2),
            order.getShippingCity(), "Package has been shipped"));
        events.add(createTrackingEvent("In Transit", LocalDateTime.now().minusDays(1),
            "Distribution Center", "Package in transit"));
        events.add(createTrackingEvent("Out for Delivery", LocalDateTime.now(),
            order.getShippingCity(), "Package out for delivery"));

        return Map.of(
            "trackingNumber", order.getTrackingNumber(),
            "status", "in_transit",
            "events", events
        );
    }

    private Map<String, Object> createTrackingEvent(String status, LocalDateTime time, String location, String description) {
        return Map.of(
            "status", status,
            "time", time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            "location", location != null ? location : "",
            "description", description
        );
    }

    private boolean isValidStatusTransition(String current, String target) {
        String upperCurrent = current.toUpperCase();
        String upperTarget = target.toUpperCase();

        if ("PENDING".equals(upperCurrent)) {
            return "PAID".equals(upperTarget) || "CANCELLED".equals(upperTarget);
        } else if ("PAID".equals(upperCurrent)) {
            return "SHIPPED".equals(upperTarget) || "CANCELLED".equals(upperTarget);
        } else if ("SHIPPED".equals(upperCurrent)) {
            return "COMPLETED".equals(upperTarget) || "CANCELLED".equals(upperTarget);
        }
        return false;
    }

    private String generateOrderNo() {
        return "VP" + System.currentTimeMillis();
    }

    private OrderResponse toOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setStatus(order.getStatus().toLowerCase());
        response.setTotalAmount(order.getTotalAmount());
        response.setTrackingNumber(order.getTrackingNumber());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setCreatedAt(order.getCreatedAt());
        response.setOrderNotes(order.getOrderNotes());

        // Shipping address
        ShippingAddress shippingAddress = new ShippingAddress(
            order.getShippingName(),
            order.getShippingPhone(),
            order.getShippingCountry(),
            order.getShippingCity(),
            order.getShippingDistrict(),
            order.getShippingDetail()
        );
        response.setShippingAddress(shippingAddress);

        // Items
        List<OrderItemResponse> items = order.getItems().stream()
            .map(item -> {
                OrderItemResponse itemResponse = new OrderItemResponse(
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getImageUrl(),
                    item.getPrice(),
                    item.getQuantity()
                );
                itemResponse.setFlavor(item.getFlavor());
                itemResponse.setNotes(item.getNotes());
                return itemResponse;
            })
            .collect(Collectors.toList());
        response.setItems(items);

        return response;
    }

    private OrderResponse toAdminOrderResponse(Order order) {
        OrderResponse response = toOrderResponse(order);
        response.setUserEmail(order.getUser().getEmail());
        return response;
    }
}
