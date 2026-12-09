package com.example.shipping.service;

import com.example.shipping.dto.ShipmentRequest;
import com.example.shipping.entity.Shipment;
import com.example.shipping.entity.ShipmentStatus;
import com.example.shipping.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentService {
    private final ShipmentRepository shipmentRepository;

    public Shipment create(ShipmentRequest req) {
        log.info("Request for order {}", req.orderId());

        Shipment shipment = new Shipment();
        shipment.setOrderId(req.orderId());
        shipment.setShippingAddress(req.shippingAddress());
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setCreatedAt(LocalDateTime.now());

        Shipment save = shipmentRepository.save(shipment);

        log.info("Shipment {} created", save.getId());

        return save;
    }

    public List<Shipment> getAll() {
        return shipmentRepository.findAll();
    }

    public Shipment getById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shipment " + id + " doesn't exist."
                ));
    }

    public Shipment update(Long id, ShipmentRequest request) {
        Shipment shipment = getById(id);
        shipment.setOrderId(request.orderId());
        shipment.setShippingAddress(request.shippingAddress());
        log.info("Shipment {} updated", id);
        return shipmentRepository.save(shipment);
    }

    public void delete(Long id) {
        if (!shipmentRepository.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment"
                    + id + " not found");
        }
        log.info("Shipment {} deleted", id);
    }
}
