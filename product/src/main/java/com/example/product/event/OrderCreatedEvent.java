package com.example.product.event;

import java.time.LocalDateTime;

public record OrderCreatedEvent(
        String eventId,
        String eventType,
        Long orderId,
        Long productId,
        Integer quantity,
        LocalDateTime createdAt
) {
}
