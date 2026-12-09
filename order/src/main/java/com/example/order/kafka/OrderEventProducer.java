package com.example.order.kafka;

import com.example.order.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public OrderEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.order-events}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        String key = String.valueOf(event.orderId());
        kafkaTemplate.send(topic, key, event).whenComplete(
                (result, ex) -> {
                    if(ex != null) {
                        log.error("Order {} publish failed", event.orderId(), ex);
                    }
                    else {
                        log.info("Published event for order {}", event.orderId());
                    }
                });
    }
}
