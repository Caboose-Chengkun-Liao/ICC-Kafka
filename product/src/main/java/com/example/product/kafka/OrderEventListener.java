package com.example.product.kafka;

import com.example.product.event.OrderCreatedEvent;
import com.example.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {
    private final ProductService productService;

    @KafkaListener(topics = "${app.kafka.topics.order-events}")
    public void onOrderEvent(OrderCreatedEvent e) {
        if(!e.eventType().equals("ORDER_CREATED")) {
            log.warn("Ignoring event type {}", e.eventType());
            return;
        }
        productService.handleOrderCreated(e);
    }
}
