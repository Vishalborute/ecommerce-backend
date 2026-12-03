package com.example.vishal.ecommerce_backend.dto;

import lombok.Data;

@Data
public class CategoryResponseDTO {

    private Long id;
    private String name;
    private long productCount;
}
