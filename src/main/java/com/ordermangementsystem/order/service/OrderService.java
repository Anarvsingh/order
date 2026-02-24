package com.ordermangementsystem.order.service;

import com.ordermangementsystem.order.dto.OrderRequest;
import com.ordermangementsystem.order.dto.OrderResponse;
import com.ordermangementsystem.order.event.OrderCreatedEvent;
import com.ordermangementsystem.order.model.Order;
import com.ordermangementsystem.order.model.OrderStatus;
import com.ordermangementsystem.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Step 1: Persist the order as PENDING, then publish an OrderCreatedEvent.
     * The event is picked up by OrderOrchestrator which chains steps 2–6
     * in its own transaction (REQUIRES_NEW) so failures don't roll back step 1.
     */
    public OrderResponse createOrder(OrderRequest request) {
        log.info("=== STEP 1: Creating order for customer {} ===", request.getCustomerId());

        Order order = saveNewOrder(request);
        log.info("Order {} created with status PENDING", order.getId());

        // Publish — OrderOrchestrator listens and runs in REQUIRES_NEW
        eventPublisher.publishEvent(new OrderCreatedEvent(this, order));

        // Re-fetch to get the latest status after orchestration
        Order updated = orderRepository.findById(order.getId()).orElse(order);
        return toResponse(updated, buildMessage(updated.getStatus()));
    }

    @Transactional
    public Order saveNewOrder(OrderRequest request) {
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .totalAmount(request.getTotalAmount())
                .status(OrderStatus.PENDING)
                .build();
        return orderRepository.save(order);
    }

    /**
     * Step 5: Mark the order as COMPLETED after delivery has started.
     */
    @Transactional
    public void completeOrder(Long orderId) {
        log.info("=== STEP 5: Marking order {} as COMPLETED ===", orderId);
        Order order = getOrderOrThrow(orderId);
        order.setStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);
        log.info("Order {} status updated to COMPLETED", orderId);
    }

    /**
     * Mark the order as FAILED (used by orchestrator on any exception).
     */
    @Transactional
    public void failOrder(Long orderId) {
        log.error("Marking order {} as FAILED", orderId);
        Order order = getOrderOrThrow(orderId);
        order.setStatus(OrderStatus.FAILED);
        orderRepository.save(order);
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {
        Order order = getOrderOrThrow(orderId);
        order.setStatus(status);
        orderRepository.save(order);
        log.info("Order {} status updated to {}", orderId, status);
    }

    public OrderResponse getOrder(Long orderId) {
        Order order = getOrderOrThrow(orderId);
        return toResponse(order, buildMessage(order.getStatus()));
    }

    private Order getOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }

    private OrderResponse toResponse(Order order, String message) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .message(message)
                .build();
    }

    private String buildMessage(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Order created and is being processed.";
            case PAYMENT_PROCESSED -> "Payment has been processed.";
            case STOCK_DEDUCTED -> "Stock has been reserved.";
            case DELIVERY_STARTED -> "Delivery has been initiated.";
            case COMPLETED -> "Order completed successfully!";
            case FAILED -> "Order processing failed. Please try again.";
        };
    }
}
