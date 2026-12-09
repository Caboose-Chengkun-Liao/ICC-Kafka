package com.example.product.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter
@Setter
public class Product {
    private Long id;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
}
