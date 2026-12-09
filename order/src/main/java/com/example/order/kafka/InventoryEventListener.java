package com.example.order.kafka;

import com.example.order.event.InventoryReservedEvent;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventListener {
    private final OrderService orderService;

    @KafkaListener(topics = "${app.kafka.topics.inventory-events}")
    public void onOrderEvent(InventoryReservedEvent e) {
        if(!e.eventType().equals("INVENTORY_RESERVED")) {
            log.warn("Ignoring event type {}", e.eventType());
            return;
        }
        orderService.handleInventoryReserved(e);
    }
}
