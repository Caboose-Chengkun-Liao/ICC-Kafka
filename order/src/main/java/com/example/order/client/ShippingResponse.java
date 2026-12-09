package com.example.order.client;

import java.time.LocalDateTime;

public record ShippingResponse(
        Long id,
        Long orderId,
        String shippingAddress,
        String status,
        LocalDateTime createdAt
) {
}
