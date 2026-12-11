package com.example.order.service;

import com.example.order.client.ShippingClient;
import com.example.order.client.ShippingRequest;
import com.example.order.client.ShippingResponse;
import com.example.order.entity.Order;
import com.example.order.entity.OrderStatus;
import com.example.order.event.InventoryReservedEvent;
import com.example.order.kafka.OrderEventProducer;
import com.example.order.repository.OrderRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrderEventProducer orderEventProducer;

    @Mock
    private ShippingClient shippingClient;

    private OrderService orderService;

    @Test
    void testInventoryReserved() {
        OrderRepository repository = new OrderRepository();

        orderService = new OrderService(repository, orderEventProducer, shippingClient);

        Order order = new Order();
        order.setProductId(1L);
        order.setQuantity(2);
        order.setShippingAddress("Chicago");
        order.setStatus(OrderStatus.PENDING);
        repository.save(order);

        Mockito.when(shippingClient.createShipment(Mockito.any())).thenReturn(new ShippingResponse(10001L, 1001L, "Chicago", "CREATED", LocalDateTime.now()));

        InventoryReservedEvent event = new InventoryReservedEvent("test", "INVENTORY_RESERVED", 1001L, 1L, 2, 8, LocalDateTime.now());

        orderService.handleInventoryReserved(event);

        Order updated = repository.findById(1001L).orElseThrow();
        Assertions.assertThat(updated.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        Assertions.assertThat(updated.getShipmentId()).isEqualTo(10001L);
        Mockito.verify(shippingClient).createShipment(new ShippingRequest(1001L, "Chicago"));

    }
}
