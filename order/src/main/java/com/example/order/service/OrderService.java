package com.example.order.service;

import com.example.order.client.ShippingClient;
import com.example.order.client.ShippingRequest;
import com.example.order.client.ShippingResponse;
import com.example.order.dto.OrderRequest;
import com.example.order.entity.Order;
import com.example.order.entity.OrderStatus;
import com.example.order.event.InventoryReservedEvent;
import com.example.order.event.OrderCreatedEvent;
import com.example.order.kafka.OrderEventProducer;
import com.example.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    private final ShippingClient shippingClient;

    public Order create(OrderRequest request) {
        validate(request);

        Order order = new Order();
        order.setProductId(request.productId());
        order.setQuantity(request.quantity());
        order.setShippingAddress(request.shippingAddress());
        order.setStatus(OrderStatus.PENDING);
        order.setShipmentId(null);
        order.setCreatedAt(LocalDateTime.now());

        Order saved = orderRepository.save(order);
        log.info("Order {} created with status PENDING", saved.getId());

        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                "ORDER_CREATED",
                saved.getId(),
                saved.getProductId(),
                saved.getQuantity(),
                LocalDateTime.now()
        );
        orderEventProducer.publishOrderCreated(event);

        return saved;
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order " + id + " not found"));
    }

    public void handleInventoryReserved(InventoryReservedEvent event) {
        log.info("Received INVENTORY_RESERVED event for order {}", event.orderId());

        Optional<Order> found = orderRepository.findById(event.orderId());
        if (found.isEmpty()) {
            log.warn("Order {} not found, ignoring event", event.orderId());
            return;
        }
        Order order = found.get();

        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Order {} is already {}, ignoring event", order.getId(), order.getStatus());
            return;
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        log.info("Order {} updated to CONFIRMED", order.getId());

        try {
            ShippingResponse shipment = shippingClient.createShipment(
                    new ShippingRequest(order.getId(), order.getShippingAddress()));
            order.setShipmentId(shipment.id());
            orderRepository.save(order);
            log.info("Shipment {} created for order {}", shipment.id(), order.getId());
        } catch (RestClientException ex) {
            log.error("Failed to create shipment for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    private void validate(OrderRequest request) {
        if (request.productId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productId is required");
        }
        if (request.quantity() == null || request.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be > 0");
        }
        if (request.shippingAddress() == null || request.shippingAddress().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "shippingAddress is required");
        }
    }
}
