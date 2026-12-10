package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.PatchRequestDTO;
import com.example.vishal.ecommerce_backend.dto.ProductRequestDTO;
import com.example.vishal.ecommerce_backend.dto.ProductResponseDTO;
import com.example.vishal.ecommerce_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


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
    public ProductResponseDTO getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponseDTO>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(productService.getAllProducts(page, size));
    }

    @PutMapping("{id}")
    public ProductResponseDTO updateProduct(@Valid @RequestBody ProductRequestDTO requestDTO, @PathVariable Long id) {
        return productService.updateProduct(requestDTO, id);
    }

    @PatchMapping("{id}")
    public ProductResponseDTO patchProduct(@Valid @RequestBody PatchRequestDTO patchRequestDTO, @PathVariable Long id) {
        return productService.patchProduct(patchRequestDTO, id);

    }

    @DeleteMapping("{id}")
    public String deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

}
