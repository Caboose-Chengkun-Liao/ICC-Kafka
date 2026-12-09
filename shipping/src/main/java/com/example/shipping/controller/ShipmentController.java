package com.example.shipping.controller;

import com.example.shipping.dto.ShipmentRequest;
import com.example.shipping.entity.Shipment;
import com.example.shipping.service.ShipmentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@AllArgsConstructor
public class ShipmentController {
    private final ShipmentService shipmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Shipment create(@RequestBody ShipmentRequest request) {
        return shipmentService.create(request);
    }

    @GetMapping
    public List<Shipment> getAll() {
        return shipmentService.getAll();
    }

    @GetMapping("/{id}")
    public Shipment getById(@PathVariable Long id) {
        return shipmentService.getById(id);
    }

    @PutMapping("/{id}")
    public Shipment update(@PathVariable Long id, @RequestBody ShipmentRequest request) {
        return shipmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        shipmentService.delete(id);
    }
}
