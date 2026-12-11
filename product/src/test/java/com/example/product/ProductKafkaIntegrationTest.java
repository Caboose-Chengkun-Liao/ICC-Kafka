package com.example.product;

import com.example.product.dto.ProductRequest;
import com.example.product.entity.Product;
import com.example.product.event.OrderCreatedEvent;
import com.example.product.service.ProductService;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@SpringBootTest
@EmbeddedKafka(
        partitions = 1,
        topics = {"order-events", "inventory-events"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
public class ProductKafkaIntegrationTest {
    @Autowired
    private ProductService productService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void orderCreatedTest() {
        Product product = productService.create(
                new ProductRequest("Laptop", new BigDecimal("999.99"), 10)
        );

        OrderCreatedEvent event = new OrderCreatedEvent(
                "evt-1", "ORDER_CREATED", 1001L, product.getId(), 2, LocalDateTime.now()
        );
        kafkaTemplate.send("order-events", "1001", event);

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(
                () -> Assertions.assertThat(productService.getById(product.getId()).getQuantity()).isEqualTo(8));
    }
}
