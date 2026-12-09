package com.example.product.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic orderEventTopic(@Value("${app.kafka.topics.order-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryEventTopic(@Value("${app.kafka.topics.inventory-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

}
