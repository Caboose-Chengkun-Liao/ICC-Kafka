package com.example.order.client;

public record ShippingRequest(Long orderId, String shippingAddress) {
}
