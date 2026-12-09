package com.example.product.service;

import com.example.product.dto.ProductRequest;
import com.example.product.entity.Product;
import com.example.product.event.InventoryReservedEvent;
import com.example.product.event.OrderCreatedEvent;
import com.example.product.kafka.InventoryEventProducer;
import com.example.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    private final ProductRepository productRepository;
    private final InventoryEventProducer inventoryEventProducer;

    public Product create(ProductRequest request) {
        validate(request);

        Product product = new Product();
        product.setProductName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());

        Product saved = productRepository.save(product);
        log.info("Product {} created: name={}, quantity={}", saved.getId(), saved.getProductName(), saved.getQuantity());
        return saved;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product " + id + " not found"));
    }

    public Product update(Long id, ProductRequest request) {
        validate(request);

        Product product = getById(id);
        product.setProductName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());

        log.info("Product {} updated", id);
        return productRepository.save(product);
    }

    public void delete(Long id) {
        if (!productRepository.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found");
        }
        log.info("Product {} deleted", id);
    }

    private void validate(ProductRequest request) {
        if (request.quantity() == null || request.quantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be >= 0");
        }
    }

    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received ORDER_CREATED event for order {}", event.orderId());

        Optional<Product> reserved = productRepository.reserve(event.productId(), event.quantity());

        if(reserved.isEmpty()) {
            log.warn("Cannot reserve {} of product {} for order {} (not found or insufficient)",
                    event.quantity(),
                    event.productId(),
                    event.orderId()
            );
            return;
        }

        Product p = reserved.get();
        int after = p.getQuantity();
        log.info("Product {} inventory changed from {} to {}", p.getId(), after + event.quantity(), after);

        inventoryEventProducer.publishInventoryReserved(new InventoryReservedEvent(
                UUID.randomUUID().toString(), "INVENTORY_RESERVED",
                event.orderId(), p.getId(), event.quantity(), after, LocalDateTime.now()
        ));
    }
}
