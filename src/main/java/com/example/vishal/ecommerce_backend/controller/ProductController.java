package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.PatchRequest;
import com.example.vishal.ecommerce_backend.dto.ProductRequest;
import com.example.vishal.ecommerce_backend.dto.ProductResponse;
import com.example.vishal.ecommerce_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping()
    public ProductResponse addProduct(@Valid @RequestBody ProductRequest requestDTO) {
        return productService.addProduct(requestDTO);
    }

    @GetMapping("{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    @GetMapping("getAll")
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        // this is how the url will look
        // http://localhost:8080/api/products/getAll?page=0&size=5&sortBy=price&direction=asc
        return ResponseEntity.ok(productService.getAllProducts(page, size, sortBy, direction));
    }

    @GetMapping("search")
    // here,in the url if keyword is not passed Spring Boot assigns null to it
    // and allows the request to reach the service
    public List<ProductResponse> searchProducts(@RequestParam(required = false) String keyword) {
        return productService.searchProduct(keyword);
    }


    // <---filter product by category--->
    @GetMapping("category/{categoryId}")
    public List<ProductResponse> getProductsByCategory(@PathVariable Long categoryId) {
        return productService.getProductsByCategory(categoryId);
    }

    // <---filter product by price--->
    @GetMapping("price")
    public List<ProductResponse> getProductsByPrice(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        return productService.getProductsByPrice(minPrice, maxPrice);
    }


    // <---filter products by price greater than a given price--->
    @GetMapping("/price/greater-than")
    public List<ProductResponse> getProductsByPriceGreaterThan(
            @RequestParam BigDecimal price) {
        return productService.getProductsByPriceGreaterThan(price);
    }

    // <---filter products by price less than a given price--->
    @GetMapping("/price/less-than")
    public List<ProductResponse> getProductsByPriceLessThan(
            @RequestParam BigDecimal price) {
        return productService.getProductsByPriceLessThan(price);
    }

    @PutMapping("{id}")
    public ProductResponse updateProduct(@Valid @RequestBody ProductRequest requestDTO, @PathVariable Long id) {
        return productService.updateProduct(requestDTO, id);
    }

    @PatchMapping("{id}")
    public ProductResponse patchProduct(@Valid @RequestBody PatchRequest patchRequestDTO, @PathVariable Long id) {
        return productService.patchProduct(patchRequestDTO, id);

    }

    @DeleteMapping("{id}")
    public String deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

}
