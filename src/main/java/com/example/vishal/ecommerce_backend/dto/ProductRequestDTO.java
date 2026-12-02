package com.example.vishal.ecommerce_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class ProductRequestDTO {

    @NotBlank(message = "product name is required")
    private String name;

    @NotNull(message = "price is required")
    @Positive(message = "price should be greater than zero")
    private BigDecimal price;

    @NotNull(message = "category id is required")
    private Long categoryId;
}
