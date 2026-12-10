package com.example.vishal.ecommerce_backend.service;

import com.example.vishal.ecommerce_backend.dto.PatchRequestDTO;
import com.example.vishal.ecommerce_backend.dto.ProductRequestDTO;
import com.example.vishal.ecommerce_backend.dto.ProductResponseDTO;
import com.example.vishal.ecommerce_backend.entity.Category;
import com.example.vishal.ecommerce_backend.entity.Product;
import com.example.vishal.ecommerce_backend.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {


    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    //constructure bean injection
    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    // method to find product by id
    private Product findProductById(Long id) {
        return productRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));
    }

    //method to convert Product -> productResponseDTO
    private ProductResponseDTO convertToProductResponseDTO(Product product) {

        ProductResponseDTO responseDTO = new ProductResponseDTO();

        responseDTO.setId(product.getId());
        responseDTO.setName(product.getName());
        responseDTO.setPrice(product.getPrice());
        responseDTO.setCategoryId(product.getCategory().getId());
        responseDTO.setCategoryName(product.getCategory().getName());

        return responseDTO;
    }


    // add product
    public ProductResponseDTO addProduct(ProductRequestDTO requestDTO) {

        //validate if product name already exits or not
        if (productRepository.existsByName(requestDTO.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "product name already exists");
        }

        //check if the category in which product is added exists
        Category category = categoryService.getCategoryById(requestDTO.getCategoryId());

        Product product = new Product();
        product.setName(requestDTO.getName());
        product.setPrice(requestDTO.getPrice());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

        return convertToProductResponseDTO(savedProduct);
    }


    // get a product with an id
    public ProductResponseDTO getProduct(Long id) {
        Product product = findProductById(id);
        return convertToProductResponseDTO(product);
    }


    // get all products
    // implemented pagination
    public Page<ProductResponseDTO> getAllProducts(int page, int size, String sortBy, String direction) {

        if (!List.of("id", "name", "price").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field"
            );
        }

        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting direction"
            );
        }
        Sort sort;
        if (direction.equalsIgnoreCase("desc")) {
            sort = Sort.by(sortBy).descending();
        } else {
            sort = Sort.by(sortBy).ascending();
        }


        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(this::convertToProductResponseDTO);
    }

    //filter products
    public List<ProductResponseDTO> getProductsByCategory(Long categoryId) {
        Category category = categoryService.getCategoryById(categoryId);

        List<Product> products = productRepository.findByCategoryId(category.getId());
        return products.stream()
                .map(this::convertToProductResponseDTO)
                .toList();
    }


    //update product
    public ProductResponseDTO updateProduct(ProductRequestDTO requestDTO, Long id) {
        Category category = categoryService.getCategoryById(requestDTO.getCategoryId());

        Product product = findProductById(id);

        // leave the current product and check if other product have the same name
        if (productRepository.existsByNameAndIdNot(requestDTO.getName(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "product name already exists"
            );
        }

        product.setName(requestDTO.getName());
        product.setCategory(category);
        product.setPrice(requestDTO.getPrice());
        productRepository.save(product);

        return convertToProductResponseDTO(product);
    }

    // update a specific data
    public ProductResponseDTO patchProduct(PatchRequestDTO patchRequestDTO, Long id) {
        Product product = findProductById(id);

        if (patchRequestDTO.getName() != null) {

            if (patchRequestDTO.getName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Product name cannot be blank"
                );
            }

            if (productRepository.existsByNameAndIdNot(patchRequestDTO.getName(), id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "name already present"
                );
            }

            product.setName(patchRequestDTO.getName());
        }

        if (patchRequestDTO.getPrice() != null) {
            product.setPrice(patchRequestDTO.getPrice());
        }

        if (patchRequestDTO.getCategoryId() != null) {

            Category category = categoryService.getCategoryById(patchRequestDTO.getCategoryId());
            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);

        return convertToProductResponseDTO(savedProduct);
    }


    // remove product
    public String deleteProduct(Long id) {
        Product product = findProductById(id);
        productRepository.delete(product);
        return "Product removed";
    }

    //search product
    public List<ProductResponseDTO> searchProduct(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "keyword cannot be empty"
            );
        }
        List<Product> products = productRepository.findByNameContainingIgnoreCase(keyword);

        return products.stream()
                .map(this::convertToProductResponseDTO)
                .toList();
    }

    // <---filter products by price--->
    public List<ProductResponseDTO> getProductsByPrice(BigDecimal minPrice, BigDecimal maxPrice) {

        if (minPrice.compareTo(BigDecimal.ZERO) < 0 ||
                maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Price should be positive"
            );
        }

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "minimum price cannot be greater than maximum price"
            );
        }
        List<Product> products = productRepository.findByPriceBetween(minPrice, maxPrice);

        return products.stream()
                .map(this::convertToProductResponseDTO)
                .toList();
    }

    // <---filter products by price greater than a given price--->
    public List<ProductResponseDTO> getProductsByPriceGreaterThan(BigDecimal price){
        if (price.compareTo(BigDecimal.ZERO) < 0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "price should be greater than 0"
            );
        }

        List<Product> products = productRepository.findByPriceGreaterThan(price);
        return products.stream()
                .map(this::convertToProductResponseDTO)
                .toList();
    }

    // <---filter products by price less than a given price--->
    public List<ProductResponseDTO> getProductsByPriceLessThan(BigDecimal price){
        if (price.compareTo(BigDecimal.ZERO) < 0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "price should be greater than 0"
            );
        }

        List<Product> products = productRepository.findByPriceLessThan(price);
        return products.stream()
                .map(this::convertToProductResponseDTO)
                .toList();
    }

}
