package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository for the books table.
 * Spring Data JPA creates the implementation automatically.
 * Methods like findAll(), findById(), save() and delete() come from JpaRepository.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    // JPQL query with a JOIN: loads every book together with its category, sorted by title
    @Query("SELECT b FROM Book b JOIN FETCH b.category ORDER BY b.title")
    List<Book> findAllWithCategory();

    // Spring builds the SQL from the method name:
    // SELECT ... FROM books WHERE LOWER(title) LIKE LOWER('%keyword%') ORDER BY title
    List<Book> findByTitleContainingIgnoreCaseOrderByTitleAsc(String title);

    List<Book> findByAuthorContainingIgnoreCaseOrderByTitleAsc(String author);

    List<Book> findByCategoryIdOrderByTitleAsc(Long categoryId);

    long countByCategoryId(Long categoryId);

    long countByAvailableTrue();

    boolean existsByIsbn(String isbn);

    // Used when editing: is the ISBN used by a DIFFERENT book?
    boolean existsByIsbnAndIdNot(String isbn, Long id);

    // Native SQL UPDATE: moves all books from one category to another
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE books SET category_id = :newCategoryId WHERE category_id = :oldCategoryId",
            nativeQuery = true)
    int moveBooksToCategory(@Param("oldCategoryId") Long oldCategoryId,
                            @Param("newCategoryId") Long newCategoryId);
}
