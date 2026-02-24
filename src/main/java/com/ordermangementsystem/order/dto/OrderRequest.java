package com.ordermangementsystem.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    private Long customerId;
    private Long productId;
    private Integer quantity;
    private Double totalAmount;
}
