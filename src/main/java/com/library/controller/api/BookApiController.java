package com.library.controller.api;

import com.library.dto.BookForm;
import com.library.dto.BookResponse;
import com.library.entity.Book;
import com.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Small REST API that returns JSON instead of HTML pages.
 * It uses the same BookService as the web pages, so the business rules are the same.
 */
@RestController
@RequestMapping("/api/books")
public class BookApiController {

    private final BookService bookService;

    public BookApiController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET /api/books  or  GET /api/books?keyword=orwell&searchBy=author
    @GetMapping
    public List<BookResponse> getBooks(@RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "title") String searchBy) {
        return bookService.search(keyword, searchBy).stream()
                .map(BookResponse::from)
                .toList();
    }

    // GET /api/books/1 -> 200 OK, or 404 if not found
    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return BookResponse.from(bookService.findById(id));
    }

    // POST /api/books -> 201 Created
    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookForm form) {
        Book saved = bookService.create(form);
        return ResponseEntity.created(URI.create("/api/books/" + saved.getId()))
                .body(BookResponse.from(saved));
    }

    // PUT /api/books/1 -> 200 OK
    @PutMapping("/{id}")
    public BookResponse updateBook(@PathVariable Long id, @Valid @RequestBody BookForm form) {
        return BookResponse.from(bookService.update(id, form));
    }

    // DELETE /api/books/1 -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
