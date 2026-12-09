package com.example.shipping.dto;

public record ShipmentRequest(
   Long orderId, String shippingAddress
) {}
