package com.library;

import com.library.dto.BookForm;
import com.library.dto.CategoryForm;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.exception.InvalidOperationException;
import com.library.service.BookService;
import com.library.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests: the whole Spring application starts and the services work
 * with real repositories and an in-memory H2 database (see src/test/resources).
 * @Transactional rolls back every test, so the tests do not affect each other.
 */
@SpringBootTest
@Transactional
class LibraryIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private CategoryService categoryService;

    private Category createCategory(String name) {
        CategoryForm form = new CategoryForm();
        form.setName(name);
        form.setDescription(name + " books");
        return categoryService.create(form);
    }

    private Book createBook(String title, String author, String isbn, Category category) {
        BookForm form = new BookForm();
        form.setTitle(title);
        form.setAuthor(author);
        form.setIsbn(isbn);
        form.setPublicationYear(2020);
        form.setAvailable(true);
        form.setCategoryId(category.getId());
        return bookService.create(form);
    }

    @Test
    void bookIsSavedWithItsCategory() {
        Category programming = createCategory("Programming");
        Book book = createBook("Effective Java", "Joshua Bloch", "978-0134685991", programming);

        Book loaded = bookService.findById(book.getId());
        assertThat(loaded.getTitle()).isEqualTo("Effective Java");
        assertThat(loaded.getCategory().getName()).isEqualTo("Programming");
    }

    @Test
    void searchByTitleAndAuthorWorks() {
        Category fiction = createCategory("Fiction");
        createBook("Nineteen Eighty-Four", "George Orwell", "978-0451524935", fiction);
        createBook("The Hobbit", "J.R.R. Tolkien", "978-0547928227", fiction);

        assertThat(bookService.search("hobbit", "title")).hasSize(1);
        assertThat(bookService.search("orwell", "author")).hasSize(1);
        assertThat(bookService.search("", "title")).hasSize(2);
    }

    @Test
    void duplicateIsbnIsRejected() {
        Category databases = createCategory("Databases");
        createBook("Learning SQL", "Alan Beaulieu", "978-1492057611", databases);

        assertThatThrownBy(() -> createBook("Another Book", "Someone", "978-1492057611", databases))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void categoryWithBooksCannotBeDeleted() {
        Category history = createCategory("History");
        createBook("Sapiens", "Yuval Noah Harari", "978-0062316097", history);

        assertThatThrownBy(() -> categoryService.delete(history.getId()))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("still contains 1 book");
    }

    @Test
    void moveBooksAndDeleteMovesBooksInOneTransaction() {
        Category oldCategory = createCategory("Old Category");
        Category newCategory = createCategory("New Category");
        createBook("Book One", "Author One", "978-0000000001", oldCategory);
        createBook("Book Two", "Author Two", "978-0000000002", oldCategory);

        int moved = categoryService.moveBooksAndDelete(oldCategory.getId(), newCategory.getId());

        assertThat(moved).isEqualTo(2);
        assertThat(bookService.findByCategory(newCategory.getId())).hasSize(2);
        assertThat(categoryService.findAll()).extracting(Category::getName).doesNotContain("Old Category");
    }
}
