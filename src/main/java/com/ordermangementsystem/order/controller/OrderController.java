package com.ordermangementsystem.order.controller;

import com.ordermangementsystem.order.dto.OrderRequest;
import com.ordermangementsystem.order.dto.OrderResponse;
import com.ordermangementsystem.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/orders
     * Creates a new order and triggers the full 6-step lifecycle.
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
        log.info("Received order request: customer={}, product={}, qty={}, amount={}",
                request.getCustomerId(), request.getProductId(),
                request.getQuantity(), request.getTotalAmount());

        OrderResponse response = orderService.createOrder(request);
        HttpStatus status = response.getStatus().name().equals("FAILED")
                ? HttpStatus.INTERNAL_SERVER_ERROR
                : HttpStatus.CREATED;

        return ResponseEntity.status(status).body(response);
    }

    /**
     * GET /api/orders/{id}
     * Retrieves an order by its ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        OrderResponse response = orderService.getOrder(id);
        return ResponseEntity.ok(response);
    }
}
