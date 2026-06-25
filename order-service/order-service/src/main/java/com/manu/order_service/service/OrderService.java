package com.manu.order_service.service;

import com.manu.common.dto.ApiResponse;
import com.manu.common.constant.OrderStatus;
import com.manu.common.exception.BadRequestException;
import com.manu.common.exception.ForbiddenException;
import com.manu.common.exception.ResourceNotFoundException;
import com.manu.order_service.client.PaymentServiceClient;
import com.manu.order_service.client.ProductServiceClient;
import com.manu.order_service.client.dto.AdjustStockClientRequest;
import com.manu.order_service.client.dto.PaymentClientResponse;
import com.manu.order_service.client.dto.PaymentProcessClientRequest;
import com.manu.order_service.client.dto.ProductClientResponse;
import com.manu.order_service.dto.CreateOrderRequest;
import com.manu.order_service.dto.OrderItemRequest;
import com.manu.order_service.dto.OrderItemResponse;
import com.manu.order_service.dto.OrderResponse;
import com.manu.order_service.entity.Order;
import com.manu.order_service.entity.OrderItem;
import com.manu.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(Long authenticatedUserId, String roles) {
        if (authenticatedUserId == null) {
            return orderRepository.findAll().stream().map(this::toResponse).toList();
        }

        if (hasRole(roles, "ADMIN")) {
            return orderRepository.findAll().stream().map(this::toResponse).toList();
        }

        return orderRepository.findByUserId(authenticatedUserId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findByUserId(Long userId, Long authenticatedUserId, String roles) {
        Long targetUserId = resolveTargetUserId(userId, authenticatedUserId, roles);
        return orderRepository.findByUserId(targetUserId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id, Long authenticatedUserId, String roles) {
        return toResponse(ensureAccess(getEntity(id), authenticatedUserId, roles));
    }

    public OrderResponse create(CreateOrderRequest request, Long authenticatedUserId) {
        if (request.getItems().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }

        Long userId = resolveUserId(request, authenticatedUserId);

        Order order = Order.builder()
                .orderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .userId(userId)
                .shippingAddress(request.getShippingAddress())
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            ApiResponse<ProductClientResponse> productApi = productServiceClient.getProductById(itemRequest.getProductId());
            ProductClientResponse product = productApi.getData();

            if (product == null || Boolean.FALSE.equals(product.getActive())) {
                throw new BadRequestException("Product is not available: " + itemRequest.getProductId());
            }

            if (product.getStockQuantity() == null || product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product id " + itemRequest.getProductId());
            }

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            total = total.add(lineTotal);

            order.addItem(OrderItem.builder()
                    .productId(itemRequest.getProductId())
                    .productName(product.getName())
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .totalPrice(lineTotal)
                    .build());
        }

        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PROCESSING);
        order = orderRepository.save(order);

        for (OrderItem item : order.getItems()) {
            productServiceClient.adjustStock(item.getProductId(),
                    AdjustStockClientRequest.builder().quantity(item.getQuantity()).build());
        }

        ApiResponse<PaymentClientResponse> paymentApi = paymentServiceClient.processPayment(
                PaymentProcessClientRequest.builder()
                        .orderId(order.getId())
                        .userId(order.getUserId())
                        .amount(order.getTotalAmount())
                        .paymentMethod("CARD")
                        .idempotencyKey(order.getOrderNumber())
                        .build());

        if (paymentApi.getData() == null || !"SUCCESS".equalsIgnoreCase(paymentApi.getData().getStatus())) {
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            throw new BadRequestException("Payment failed for order " + order.getOrderNumber());
        }

        order.setStatus(OrderStatus.CONFIRMED);
        return toResponse(orderRepository.save(order));
    }

    public OrderResponse cancel(Long id, Long authenticatedUserId, String roles) {
        Order order = ensureAccess(getEntity(id), authenticatedUserId, roles);
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Delivered order cannot be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    private Long resolveUserId(CreateOrderRequest request, Long authenticatedUserId) {
        if (authenticatedUserId != null) {
            return authenticatedUserId;
        }

        if (request.getUserId() != null) {
            return request.getUserId();
        }

        throw new BadRequestException("User id is required");
    }

    private Long resolveTargetUserId(Long requestedUserId, Long authenticatedUserId, String roles) {
        if (authenticatedUserId == null || hasRole(roles, "ADMIN")) {
            return requestedUserId;
        }

        if (!authenticatedUserId.equals(requestedUserId)) {
            throw new ForbiddenException("You can only view your own orders");
        }

        return requestedUserId;
    }

    private Order ensureAccess(Order order, Long authenticatedUserId, String roles) {
        if (authenticatedUserId == null || hasRole(roles, "ADMIN")) {
            return order;
        }

        if (!authenticatedUserId.equals(order.getUserId())) {
            throw new ForbiddenException("You can only access your own orders");
        }

        return order;
    }

    private boolean hasRole(String roles, String requiredRole) {
        if (roles == null || roles.isBlank()) {
            return false;
        }

        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .anyMatch(role -> role.equalsIgnoreCase(requiredRole));
    }

    private Order getEntity(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .shippingAddress(order.getShippingAddress())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .items(order.getItems().stream().map(this::toResponse).toList())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemResponse toResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .build();
    }
}