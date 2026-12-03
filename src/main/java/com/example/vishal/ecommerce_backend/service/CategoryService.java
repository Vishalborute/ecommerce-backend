package com.example.vishal.ecommerce_backend.service;

import com.example.vishal.ecommerce_backend.dto.CategoryRequestDTO;
import com.example.vishal.ecommerce_backend.dto.CategoryResponseDTO;
import com.example.vishal.ecommerce_backend.entity.Category;
import com.example.vishal.ecommerce_backend.repository.CategoryRepository;
import com.example.vishal.ecommerce_backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    // construction bean injection
    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    // private method to check if category is present
    private Category findCategoryById(Long id) {
        return repository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Category not found"
                        )
                );
    }

    // private method to convert category to convertToResponseDTO
    private CategoryResponseDTO convertToResponseDTO(
            Category category) {

        CategoryResponseDTO responseDTO = new CategoryResponseDTO();

        responseDTO.setId(category.getId());
        responseDTO.setName(category.getName());

        long count = productRepository.countByCategoryId(
                category.getId()
        );

        responseDTO.setProductCount(count);

        return responseDTO;
    }

    // helper method to access findCategoryById method to other classes
    public Category getCategoryById(Long id) {
        return findCategoryById(id);
    }


    // add category
    public CategoryResponseDTO addCategory(CategoryRequestDTO requestDTO) {

        if (repository.existsByName(requestDTO.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        Category category = new Category();
        category.setName(requestDTO.getName());

        Category savedCategory = repository.save(category);

        return convertToResponseDTO(savedCategory);
    }


    // get all the categories
    public List<CategoryResponseDTO> getAllCategories() {
        List<Category> list = repository.findAll();
        List<CategoryResponseDTO> responseDTO = new ArrayList<>();

        for (Category category : list) {
            responseDTO.add(convertToResponseDTO(category));
        }

        return responseDTO;
    }

    // get category by id
    public CategoryResponseDTO getById(Long id) {
        Category category = findCategoryById(id);
        return convertToResponseDTO(category);
    }


    // update category
    public CategoryResponseDTO updateCategory(CategoryRequestDTO requestDTO, Long id) {

        Category category = findCategoryById(id);

        if (repository.existsByNameAndIdNot(
                requestDTO.getName(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        category.setName(requestDTO.getName());

        Category updatedCategory = repository.save(category);

        return convertToResponseDTO(updatedCategory);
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


