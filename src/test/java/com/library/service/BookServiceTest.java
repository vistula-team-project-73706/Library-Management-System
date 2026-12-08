package com.library.service;

import com.library.dto.BookForm;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.exception.InvalidOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for BookService.
 * The repositories are replaced by Mockito mocks, so no database is needed.
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BookService bookService;

    private BookForm createForm() {
        BookForm form = new BookForm();
        form.setTitle("Effective Java");
        form.setAuthor("Joshua Bloch");
        form.setIsbn("978-0134685991");
        form.setPublicationYear(2018);
        form.setAvailable(true);
        form.setCategoryId(1L);
        return form;
    }

    @Test
    void createSavesBookWhenIsbnIsNew() {
        Category programming = new Category("Programming", "Programming books");
        when(bookRepository.existsByIsbn("978-0134685991")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(programming));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book saved = bookService.create(createForm());

        assertThat(saved.getTitle()).isEqualTo("Effective Java");
        assertThat(saved.getCategory()).isEqualTo(programming);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createRejectsDuplicateIsbn() {
        when(bookRepository.existsByIsbn("978-0134685991")).thenReturn(true);

        assertThatThrownBy(() -> bookService.create(createForm()))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("already exists");
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void createRejectsCategoryThatDoesNotExist() {
        when(bookRepository.existsByIsbn("978-0134685991")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.create(createForm()))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("category does not exist");
    }

    @Test
    void findByIdThrowsWhenBookIsMissing() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void changeAvailabilitySwitchesTheStatus() {
        Book book = new Book("Clean Code", "Robert C. Martin", "978-0132350884", 2008, true, new Category());
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.changeAvailability(2L);

        assertThat(result.isAvailable()).isFalse();
    }
}
