package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.CategoryRequestDTO;
import com.example.vishal.ecommerce_backend.dto.CategoryResponseDTO;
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
    public CategoryResponseDTO addCategory(@Valid @RequestBody CategoryRequestDTO requestDTO) {
        return service.addCategory(requestDTO);
    }

    @GetMapping("{id}")
    public CategoryResponseDTO getCategory(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping()
    public List<CategoryResponseDTO> getAllCategories() {
        return service.getAllCategories();
    }

    @PutMapping("{id}")
    public CategoryResponseDTO updateCategory(@Valid @RequestBody CategoryRequestDTO requestDTO, @PathVariable Long id) {
        return service.updateCategory(requestDTO, id);
    }

    @DeleteMapping("{id}")
    public String deleteCategory(@PathVariable Long id) {
        return service.deleteCategory(id);
    }

}
