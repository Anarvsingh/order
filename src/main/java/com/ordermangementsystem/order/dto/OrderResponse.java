package com.ordermangementsystem.order.dto;

import com.ordermangementsystem.order.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private Long customerId;
    private Long productId;
    private Integer quantity;
    private Double totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private String message;
}
