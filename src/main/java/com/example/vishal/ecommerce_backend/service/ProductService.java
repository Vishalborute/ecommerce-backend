package com.example.vishal.ecommerce_backend.service;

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


    // add the product
    public Product addProduct(Product product) {

        // validate the request url has category and its category id
        if (product.getCategory() == null ||
                product.getCategory().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "category id is required"
            );
        }

        //validate if product name already exits or not
        if (productRepository.existsByName(product.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "product name already exists");
        }

        Category category = categoryService.getCategoryById(product.getCategory().getId());
        product.setCategory(category);
        return productRepository.save(product);
    }


    // get a product with a specific id
    public Product getProduct(Long id) {
        return findProductById(id);
    }


    // get all the products
    public List<Product> getAllProduct() {
        return productRepository.findAll();
    }


    //update product method
    public Product updateProduct(Product updatedProduct, Long id) {

        Product product = findProductById(id);

        // check if category or category id exits
        if (updatedProduct.getCategory() == null || updatedProduct.getCategory().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category ID is missing"
            );
        }

        Category category = categoryService.getCategoryById(updatedProduct.getCategory().getId());

        // leave the current product and check if other product have the same name
        if (productRepository.existsByNameAndIdNot(updatedProduct.getName(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "product name already exists"
            );
        }

        product.setName(updatedProduct.getName());
        product.setCategory(category);
        product.setPrice(updatedProduct.getPrice());

        return productRepository.save(product);
    }


    // remove a specific product
    public String deleteProduct(Long id) {
        Product product = findProductById(id);
        productRepository.delete(product);
        return "Product removed";
    }


}
