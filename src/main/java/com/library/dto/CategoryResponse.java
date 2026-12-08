package com.library.dto;

import com.library.entity.Category;

/**
 * DTO returned by the JSON API (/api/categories).
 */
public record CategoryResponse(Long id, String name, String description, long numberOfBooks) {

    public static CategoryResponse from(Category category, long numberOfBooks) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(), numberOfBooks);
    }
}
