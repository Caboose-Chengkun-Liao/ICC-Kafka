package com.example.shipping.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@Setter
@Getter
public class Shipment {
    private Long id;
    private Long orderId;
    private String shippingAddress;
    private ShipmentStatus status;
    private LocalDateTime createdAt;
}
