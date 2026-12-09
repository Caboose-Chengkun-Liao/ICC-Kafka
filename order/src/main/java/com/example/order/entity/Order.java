package com.example.order.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@Getter
@Setter
public class Order {
    private Long id;
    private Long productId;
    private Integer quantity;
    private String shippingAddress;
    private OrderStatus status;
    private Long shipmentId;
    private LocalDateTime createdAt;
}
