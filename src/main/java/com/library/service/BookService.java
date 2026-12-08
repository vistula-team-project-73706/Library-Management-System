package com.library.service;

import com.library.dto.BookForm;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.exception.InvalidOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for books.
 * Controllers call this class; this class calls the repositories.
 */
@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    // Constructor injection: Spring passes the repositories in automatically
    public BookService(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Book> findAll() {
        return bookRepository.findAllWithCategory();
    }

    /**
     * Searches by title or by author. An empty keyword returns all books.
     */
    public List<Book> search(String keyword, String searchBy) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String text = keyword.trim();
        if ("author".equals(searchBy)) {
            return bookRepository.findByAuthorContainingIgnoreCaseOrderByTitleAsc(text);
        }
        return bookRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc(text);
    }

    public List<Book> findByCategory(Long categoryId) {
        return bookRepository.findByCategoryIdOrderByTitleAsc(categoryId);
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book with ID " + id + " was not found."));
    }

    public long countBooks() {
        return bookRepository.count();
    }

    public long countAvailableBooks() {
        return bookRepository.countByAvailableTrue();
    }

    @Transactional
    public Book create(BookForm form) {
        String isbn = form.getIsbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new InvalidOperationException("A book with ISBN " + isbn + " already exists.");
        }
        Book book = new Book();
        copyFormToBook(form, book);
        return bookRepository.save(book);
    }

    @Transactional
    public Book update(Long id, BookForm form) {
        Book book = findById(id);
        String isbn = form.getIsbn().trim();
        if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new InvalidOperationException("Another book already uses ISBN " + isbn + ".");
        }
        copyFormToBook(form, book);
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = findById(id);
        bookRepository.delete(book);
    }

    /**
     * Marks an available book as borrowed, or a borrowed book as available.
     */
    @Transactional
    public Book changeAvailability(Long id) {
        Book book = findById(id);
        book.setAvailable(!book.isAvailable());
        return bookRepository.save(book);
    }

    /**
     * Converts an entity into a form object, used to fill the edit form.
     */
    public BookForm toForm(Book book) {
        BookForm form = new BookForm();
        form.setTitle(book.getTitle());
        form.setAuthor(book.getAuthor());
        form.setIsbn(book.getIsbn());
        form.setPublicationYear(book.getPublicationYear());
        form.setAvailable(book.isAvailable());
        form.setCategoryId(book.getCategory().getId());
        return form;
    }

    private void copyFormToBook(BookForm form, Book book) {
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new InvalidOperationException("The selected category does not exist."));

        book.setTitle(form.getTitle().trim());
        book.setAuthor(form.getAuthor().trim());
        book.setIsbn(form.getIsbn().trim());
        book.setPublicationYear(form.getPublicationYear());
        book.setAvailable(form.isAvailable());
        book.setCategory(category);
    }
}
