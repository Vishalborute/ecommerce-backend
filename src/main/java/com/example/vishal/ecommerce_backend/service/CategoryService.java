package com.example.vishal.ecommerce_backend.service;

import com.example.vishal.ecommerce_backend.dto.CategoryRequestDTO;
import com.example.vishal.ecommerce_backend.entity.Category;
import com.example.vishal.ecommerce_backend.repository.CategoryRepository;
import com.example.vishal.ecommerce_backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    private Category findCategoryById(Long id) {
        return repository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,  // Status: 404 Not Found
                                "Category not found"
                        )
                );
    }

    public Category getCategoryById(Long id) {
        return findCategoryById(id);
    }

    public Category addCategory(CategoryRequestDTO requestDTO) {

        if (repository.existsByName(requestDTO.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "category name already exists. Use other name"
            );
        }

        Category category = new Category();
        category.setName(requestDTO.getName());

        return repository.save(category);
    }


    public List<Category> getAllCategories() {
        List<Category> list = repository.findAll();
        if (list.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "no category found"
            );
        }

        return list;
    }

    public Category getById(Long id) {
        return findCategoryById(id);
    }


    // updating category
    public Category updateCategory(Long id, Category category) {

        Category updatedCategory = findCategoryById(id);

        // here if the name is same for the updating field then we'll receive 'category name exists' warning
        // to avoid this we have to leave the current row and check other rows for the same category name
        if (repository.existsByNameAndIdNot(category.getName(), category.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "category name already exists"
            );
        }
        updatedCategory.setName(category.getName());
        return repository.save(updatedCategory);
    }


    //delete category
    public String deleteCategory(Long id) {

        //check weather category exists before deleting
        Category category = findCategoryById(id);

        // If you try to delete a category that has products,
        // the database will normally reject the deletion because those products reference it.
        // The user may see a database error instead of a clear message.
        if (productRepository.existsByCategoryId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "cannot delete category as it contains products. Remove the products to delete the category"
            );
        }

        repository.delete(category);
        return "Category deleted";
    }
}


