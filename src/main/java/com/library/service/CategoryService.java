package com.library.service;

import com.library.dto.CategoryForm;
import com.library.entity.Category;
import com.library.exception.InvalidOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for categories.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public CategoryService(CategoryRepository categoryRepository, BookRepository bookRepository) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with ID " + id + " was not found."));
    }

    public long countCategories() {
        return categoryRepository.count();
    }

    public long countBooksInCategory(Long categoryId) {
        return bookRepository.countByCategoryId(categoryId);
    }

    /**
     * Returns category ID -> number of books, used on the categories page.
     */
    public Map<Long, Long> getBookCounts() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (Category category : findAll()) {
            counts.put(category.getId(), countBooksInCategory(category.getId()));
        }
        return counts;
    }

    @Transactional
    public Category create(CategoryForm form) {
        String name = form.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new InvalidOperationException("A category called '" + name + "' already exists.");
        }
        Category category = new Category(name, form.getDescription());
        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Long id, CategoryForm form) {
        Category category = findById(id);
        String name = form.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new InvalidOperationException("Another category is already called '" + name + "'.");
        }
        category.setName(name);
        category.setDescription(form.getDescription());
        return categoryRepository.save(category);
    }

    /**
     * Deletes a category only if it has no books.
     * Otherwise the foreign key in the books table would point to a category that no longer exists.
     */
    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        long numberOfBooks = countBooksInCategory(id);
        if (numberOfBooks > 0) {
            throw new InvalidOperationException("Category '" + category.getName() + "' still contains "
                    + numberOfBooks + " book(s). Move the books to another category first.");
        }
        categoryRepository.delete(category);
    }

    /**
     * Moves all books to another category and then deletes this category.
     *
     * @Transactional makes both steps ONE transaction (atomicity):
     * if the delete fails, the UPDATE of the books is rolled back too,
     * so the database never ends up half-changed.
     */
    @Transactional
    public int moveBooksAndDelete(Long categoryId, Long targetCategoryId) {
        if (categoryId.equals(targetCategoryId)) {
            throw new InvalidOperationException("Please choose a different category to move the books to.");
        }
        findById(categoryId);        // check that both categories exist
        findById(targetCategoryId);

        int movedBooks = bookRepository.moveBooksToCategory(categoryId, targetCategoryId);
        categoryRepository.deleteById(categoryId);
        return movedBooks;
    }
}
