package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.CategoryRequest;
import com.example.vishal.ecommerce_backend.dto.CategoryResponse;
import com.example.vishal.ecommerce_backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @PostMapping()
    public CategoryResponse addCategory(@Valid @RequestBody CategoryRequest requestDTO) {
        return service.addCategory(requestDTO);
    }

    @GetMapping("{id}")
    public CategoryResponse getCategory(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping()
    public List<CategoryResponse> getAllCategories() {
        return service.getAllCategories();
    }

    @PutMapping("{id}")
    public CategoryResponse updateCategory(@Valid @RequestBody CategoryRequest requestDTO, @PathVariable Long id) {
        return service.updateCategory(requestDTO, id);
    }

    @DeleteMapping("{id}")
    public String deleteCategory(@PathVariable Long id) {
        return service.deleteCategory(id);
    }

}
