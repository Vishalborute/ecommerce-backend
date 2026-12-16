package com.example.vishal.ecommerce_backend.repository;

import com.example.vishal.ecommerce_backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    boolean existsByName(String name);

    // this checks other product has the same product name with different Id not the current product we are checking
    boolean existsByNameAndIdNot(String name, Long id);

    // this method is important as it checks if a product has a category which is to be deleted
    // it returns true, if a product belongs to that category else false
    boolean existsByCategoryId(Long categoryId);


    // used to count the products of each category
    long countByCategoryId(Long categoryId);


    //    This is a Spring Data JPA derived query method that searches for products whose names contain the given keyword,
//    without considering uppercase or lowercase letters.
    List<Product> findByNameContainingIgnoreCase(String keyword);

    // this method is used to the list of category that belong a particular category
    // used for filtering feature
    List<Product> findByCategoryId(Long categoryId);


    //
    //
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    List<Product> findByPriceGreaterThan(BigDecimal price);

    List<Product> findByPriceLessThan(BigDecimal price);

}

