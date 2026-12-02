package com.example.vishal.ecommerce_backend.service;

import com.example.vishal.ecommerce_backend.dto.ProductRequestDTO;
import com.example.vishal.ecommerce_backend.dto.ProductResponseDTO;
import com.example.vishal.ecommerce_backend.entity.Category;
import com.example.vishal.ecommerce_backend.entity.Product;
import com.example.vishal.ecommerce_backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {


    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    private Product findProductById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));
    }


    // add  product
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
        productRepository.save(product);

        ProductResponseDTO responseDTO = new ProductResponseDTO();
        responseDTO.setName(product.getName());
        responseDTO.setPrice(product.getPrice());
        responseDTO.setCategoryName(product.getCategory().getName());

        return responseDTO;
    }


    // get a product with a specific id
    public Product getProduct(Long id) {
        return findProductById(id);
    }


    // get all products
    public List<Product> getAllProduct() {
        List<Product> list = productRepository.findAll();

        if (list.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "no products found"
            );
        }
        return productRepository.findAll();
    }


    //update product
    public Product updateProduct(ProductRequestDTO requestDTO, Long id) {

        Product product = findProductById(id);
        Category category = categoryService.getCategoryById(requestDTO.getCategoryId());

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

        return productRepository.save(product);
    }


    // remove a specific product
    public String deleteProduct(Long id) {
        Product product = findProductById(id);
        productRepository.delete(product);
        return "Product removed";
    }


}
