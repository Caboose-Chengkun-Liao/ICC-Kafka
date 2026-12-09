package com.example.product.event;

import java.time.LocalDateTime;

public record InventoryReservedEvent(
        String eventId,
        String eventType,
        Long orderId,
        Long productId,
        Integer reservedQuantity,
        Integer remainingQuantity,
        LocalDateTime createdAt
) {
}
