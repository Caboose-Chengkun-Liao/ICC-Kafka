package com.example.order.dto;

public record OrderRequest(Long productId, Integer quantity, String shippingAddress) {
}
