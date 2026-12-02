package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.ProductRequestDTO;
import com.example.vishal.ecommerce_backend.dto.ProductResponseDTO;
import com.example.vishal.ecommerce_backend.entity.Product;
import com.example.vishal.ecommerce_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping()
    public ProductResponseDTO addProduct(@Valid @RequestBody ProductRequestDTO requestDTO) {
        return productService.addProduct(requestDTO);
    }

    @GetMapping("{id}")
    public Product getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    @GetMapping()
    public List<Product> getAllProduct() {
        return productService.getAllProduct();
    }

    @PutMapping("{id}")
    public Product updateProduct(@Valid @RequestBody ProductRequestDTO requestDTO, @PathVariable Long id) {
        return productService.updateProduct(requestDTO, id);
    }

    @DeleteMapping("{id}")
    public String deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

}
