package com.example.vishal.ecommerce_backend.dto;

import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PatchRequestDTO {
    private String name;

    @Positive(message = "price should be greater than zero")
    private BigDecimal price;

    private Long categoryId;
}
