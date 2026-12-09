package com.example.shipping.repository;

import com.example.shipping.entity.Shipment;
import org.springframework.stereotype.Repository;

import java.sql.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ShipmentRepository {
    private final Map<Long, Shipment> shipments = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(10000);

    public Shipment save(Shipment s) {
        if(s.getId() == null) {
            s.setId(idGenerator.incrementAndGet());
        }

        shipments.put(s.getId(), s);
        return s;
    }

    public Optional<Shipment> findById(Long id) {
        return Optional.ofNullable(shipments.get(id));
    }

    public List<Shipment> findAll() {
        return new ArrayList<>(shipments.values());
    }

    public boolean deleteById(Long id) {
        return shipments.remove(id) != null;
    }
}
