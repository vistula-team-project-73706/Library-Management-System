package com.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) for the add/edit book form and the JSON API.
 * It holds only what the user types in. The Book entity is not exposed directly.
 */
public class BookForm {

    @NotBlank(message = "Title cannot be empty.")
    @Size(max = 200, message = "Title can have at most 200 characters.")
    private String title;

    @NotBlank(message = "Author cannot be empty.")
    @Size(max = 150, message = "Author can have at most 150 characters.")
    private String author;

    @NotBlank(message = "ISBN cannot be empty.")
    @Pattern(regexp = "[0-9Xx-]{10,17}",
            message = "ISBN must be 10-17 characters and contain only digits, hyphens or X.")
    private String isbn;

    @Min(value = 1000, message = "Publication year must be 1000 or later.")
    @Max(value = 2100, message = "Publication year must be 2100 or earlier.")
    private Integer publicationYear;

    private boolean available = true;

    @NotNull(message = "Please choose a category.")
    private Long categoryId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
