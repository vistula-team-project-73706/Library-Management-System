package com.library.dto;

import com.library.entity.Book;

/**
 * DTO returned by the JSON API (/api/books).
 * It contains the category name as plain text instead of the whole Category object.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Integer publicationYear,
        boolean available,
        Long categoryId,
        String categoryName) {

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublicationYear(),
                book.isAvailable(),
                book.getCategory().getId(),
                book.getCategory().getName());
    }
}
