package com.example.product.kafka;

import com.example.product.event.InventoryReservedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InventoryEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public InventoryEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.inventory-events}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publishInventoryReserved(InventoryReservedEvent event) {
        String key = String.valueOf(event.orderId());
        kafkaTemplate.send(topic, key, event).whenComplete(
                (result, ex) -> {
                    if(ex != null) {
                        log.error("Reservation for order {} publish failed", event.orderId(), ex);
                    }
                    else {
                        log.info("Published event for order {}", event.orderId());
                    }
                });
    }
}
