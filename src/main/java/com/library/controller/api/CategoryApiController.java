package com.library.controller.api;

import com.library.dto.CategoryResponse;
import com.library.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only JSON API for categories.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryApiController {

    private final CategoryService categoryService;

    public CategoryApiController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> getCategories() {
        return categoryService.findAll().stream()
                .map(c -> CategoryResponse.from(c, categoryService.countBooksInCategory(c.getId())))
                .toList();
    }

    @GetMapping("/{id}")
    public CategoryResponse getCategory(@PathVariable Long id) {
        return CategoryResponse.from(categoryService.findById(id), categoryService.countBooksInCategory(id));
    }
}
