package com.example.vishal.ecommerce_backend.repository;

import com.example.vishal.ecommerce_backend.entity.Category;
import com.example.vishal.ecommerce_backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    // this method is important as it checks if a product has a category which is to be deleted
    // it returns true, if a product belongs to that category else false
    boolean existsByCategoryId(Long categoryId);

}

