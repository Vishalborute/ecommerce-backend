package com.example.vishal.ecommerce_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name cannot be empty")
    @Column(unique = true, nullable = false)
    private String name;

    @NotNull(message = "Product price is required")
    @Positive(message = "Product price must be greater than zero")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;


    @NotNull(message = "Category is required")  // catches the null category at url level
    @ManyToOne(optional = false)  // catches empty category at jpa level
    @JoinColumn(name = "category_id", nullable = false)  // catches null category at database level
    private Category category;
}
