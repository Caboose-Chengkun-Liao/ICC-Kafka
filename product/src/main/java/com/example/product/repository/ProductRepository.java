package com.example.product.repository;

import com.example.product.entity.Product;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public Product save(Product p) {
        if(p.getId() == null) {
            p.setId(idGenerator.incrementAndGet());
        }

        products.put(p.getId(), p);

        return p;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public boolean deleteById(Long id) {
        return products.remove(id) != null;
    }

    public Optional<Product> reserve(Long productId, int quantity) {
        AtomicBoolean reserved = new AtomicBoolean(false);
        Product result = products.computeIfPresent(productId, (id, p) -> {
            if (p.getQuantity() >= quantity) {
                p.setQuantity(p.getQuantity() - quantity);
                reserved.set(true);
            }
            return p;

        });

        if(!reserved.get()) {
            return Optional.empty();
        }
        return Optional.ofNullable(result);
    }
}
