package com.example.vishal.ecommerce_backend.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductResponseDTO {

    private String name;
    private BigDecimal price;
    private String categoryName;
}
