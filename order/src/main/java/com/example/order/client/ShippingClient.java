package com.example.order.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class ShippingClient {
    private final RestClient restClient;
    private final String baseUrl;

    public ShippingClient(RestClient shippingRestClient,
                          @Value("${shipping.service.base-url}") String baseUrl) {
        this.restClient = shippingRestClient;
        this.baseUrl = baseUrl;
    }

    public ShippingResponse createShipment(ShippingRequest request) {
        log.info("Sending shipping request for order {} to {}", request.orderId(), baseUrl);
        return restClient.post()
                .uri("/api/shipments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ShippingResponse.class);
    }
}

