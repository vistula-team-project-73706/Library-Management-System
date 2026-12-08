package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for the add/edit category form.
 */
public class CategoryForm {

    @NotBlank(message = "Category name cannot be empty.")
    @Size(max = 100, message = "Category name can have at most 100 characters.")
    private String name;

    @Size(max = 255, message = "Description can have at most 255 characters.")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
