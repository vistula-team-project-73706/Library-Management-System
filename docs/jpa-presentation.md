# Spring Data JPA & Database Integration - Presentation Notes

Presenter: **Manuel Vazhakal** - Spring Data JPA, repositories, SQL `UPDATE` and `DELETE`, `JOIN` examples, transactions and ACID, and database integration.

Target duration: **20 minutes** (including live demo / screenshots).

Related files:
- Entities: [`../src/main/java/com/library/entity/Book.java`](../src/main/java/com/library/entity/Book.java), [`../src/main/java/com/library/entity/Category.java`](../src/main/java/com/library/entity/Category.java)
- Repositories: [`../src/main/java/com/library/repository/BookRepository.java`](../src/main/java/com/library/repository/BookRepository.java), [`../src/main/java/com/library/repository/CategoryRepository.java`](../src/main/java/com/library/repository/CategoryRepository.java)
- Service (Transactions): [`../src/main/java/com/library/service/CategoryService.java`](../src/main/java/com/library/service/CategoryService.java)
- SQL & Docs: [`../database/sql-examples.sql`](../database/sql-examples.sql), [`architecture.md`](architecture.md)

---

## 20-Minute Pacing Plan

| Time | Duration | Section | What to Show |
|---|---|---|---|
| 0:00 - 2:00 | 2 min | 1. Database Integration & Layer Flow | Architecture diagram, `application-local.properties` security |
| 2:00 - 5:00 | 3 min | 2. ORM & Entity Mapping | `Category.java` and `Book.java` annotations |
| 5:00 - 9:00 | 4 min | 3. Spring Data JPA Repositories | `BookRepository.java`, derived queries, `JOIN FETCH` (N+1) |
| 9:00 - 12:30 | 3.5 min | 4. SQL `UPDATE`, `DELETE`, and `JOIN` | `moveBooksToCategory()`, `database/sql-examples.sql` |
| 12:30 - 16:30 | 4 min | 5. Transactions & ACID | `CategoryService.moveBooksAndDelete()`, ACID table, `BEGIN`/`ROLLBACK` |
| 16:30 - 19:00 | 2.5 min | 6. Live Demo & Verification | Running app (`localhost:8080`) or `screenshots/` walkthrough |
| 19:00 - 20:00 | 1 min | 7. Wrap-up & Handoff | Summary of guarantees + open floor for Q&A |

---

## 1. Database Integration & Layer Flow (0:00 - 2:00)

### How Java Talks to PostgreSQL

The application uses a strict layered architecture. My part sits right between the business logic (`Service`) and PostgreSQL (`library_db`):

```text
Controller  ->  Service  ->  Repository (Spring Data JPA)  ->  Hibernate (ORM)  ->  JDBC Driver  ->  PostgreSQL (library_db)
```

- **Spring Data JPA** lets us declare Java interfaces instead of writing repetitive JDBC connection, `PreparedStatement`, and `ResultSet` code.
- **Hibernate** is the JPA provider under the hood. It translates Java method calls and JPQL queries into PostgreSQL-specific SQL and converts returned rows back into Java objects.
- **PostgreSQL JDBC Driver + HikariCP** manage the TCP connection pool to `localhost:5432/library_db`.

### Startup Validation & Credential Safety

1. On startup, Spring Boot runs `schema.sql` and `data.sql` (`spring.sql.init.mode=always`) to ensure both tables and seed data exist.
2. Hibernate then runs with `spring.jpa.hibernate.ddl-auto=validate`. It checks every `@Entity`, `@Table`, and `@Column` against the real PostgreSQL schema - if a column name or type mismatches, the app fails fast at startup rather than crashing randomly at runtime.
3. Database passwords are stored in a local `application-local.properties` file copied from `application-local.properties.example`. Because `application-local.properties` is listed in `.gitignore`, credentials never enter Git history.

**Speaking tip:** Emphasize that `ddl-auto=validate` acts as a contract check between the database team's SQL schema and the Java backend.

---

## 2. ORM & Entity Mapping (2:00 - 5:00)

Object-Relational Mapping (ORM) maps a Java class to a database table, a Java field to a column, and one Java object instance to one table row.

### `Category.java` -> `categories` Table

```java
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(name = "category_name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    public Category() {
    }
}
```

### `Book.java` -> `books` Table

```java
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "author", nullable = false, length = 150)
    private String author;

    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(name = "available", nullable = false)
    private boolean available = true;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Book() {
    }
}
```

### Key Annotations to Explain

| Annotation | Meaning in Our Project |
|---|---|
| `@Entity` | Marks the class as a JPA-managed entity tracked by Hibernate. |
| `@Table(name = "...")` | Maps `Book` to `books` and `Category` to `categories`. |
| `@Id` | Marks the primary key (`book_id` / `category_id`). |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Delegates ID generation to PostgreSQL (`GENERATED BY DEFAULT AS IDENTITY`). |
| `@Column(...)` | Translates Java camelCase (`publicationYear`, `name`) to SQL snake_case (`publication_year`, `category_name`) and mirrors `NOT NULL`, `UNIQUE`, and `VARCHAR` lengths. |
| `@ManyToOne` | Expresses the relationship: many `Book` objects point to one `Category` object. |
| `@JoinColumn(name = "category_id", nullable = false)` | Tells Hibernate that `books.category_id` is the foreign key column and cannot be `NULL`. |

### Why Both Entities Have Empty Constructors

`public Book() {}` and `public Category() {}` are required by the JPA specification. When Hibernate reads a row from PostgreSQL, it creates an empty object via Java reflection first and then populates its fields with the column values.

---

## 3. Spring Data JPA Repositories (5:00 - 9:00)

In our repository layer, we write **interfaces only** - there are zero manual implementation classes.

```java
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b FROM Book b JOIN FETCH b.category ORDER BY b.title")
    List<Book> findAllWithCategory();

    List<Book> findByTitleContainingIgnoreCaseOrderByTitleAsc(String title);

    List<Book> findByAuthorContainingIgnoreCaseOrderByTitleAsc(String author);

    List<Book> findByCategoryIdOrderByTitleAsc(Long categoryId);

    long countByCategoryId(Long categoryId);

    long countByAvailableTrue();

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE books SET category_id = :newCategoryId WHERE category_id = :oldCategoryId",
            nativeQuery = true)
    int moveBooksToCategory(@Param("oldCategoryId") Long oldCategoryId,
                            @Param("newCategoryId") Long newCategoryId);
}
```

```java
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
```

### Four Ways Spring Data JPA Generates SQL Here

1. **Built-in CRUD from `JpaRepository<Entity, Long>`**
   - `findAll()`, `findById(id)`, `save(entity)`, `delete(entity)`, `deleteById(id)`, and `count()` work immediately.
   - The second generic parameter (`Long`) tells Spring the primary key type.
   - Calling `save(book)` automatically generates an `INSERT` if `id` is `null`, or an `UPDATE ... WHERE book_id = ?` if the entity already exists.

2. **Derived Method-Name Queries**
   - Spring parses the method name at application startup and generates parameterized SQL (which also protects against SQL injection):
     - `findByTitleContainingIgnoreCaseOrderByTitleAsc(title)` -> `SELECT ... FROM books WHERE LOWER(title) LIKE LOWER('%...%') ORDER BY title ASC`
     - `countByAvailableTrue()` -> counts available books for the Home page statistics table.
     - `existsByIsbn(isbn)` -> validates uniqueness when **adding** a new book.
     - `existsByIsbnAndIdNot(isbn, id)` -> validates uniqueness when **editing** an existing book, ignoring the book's own current row so saving an unchanged ISBN does not trigger a false duplicate error.

3. **Custom JPQL with `JOIN FETCH` (Solving the N+1 Problem)**
   - `findAllWithCategory()` uses JPQL (`SELECT b FROM Book b JOIN FETCH b.category ORDER BY b.title`), which queries Java entity/field names (`Book`, `b.category`) rather than raw table names.
   - `@ManyToOne` is loaded **eagerly** by default, so without `JOIN FETCH` Hibernate first runs **1 query** for the books and then **extra `SELECT` queries** to load their categories - one for each different category (up to 5 with our sample data, because a category that is already loaded is reused). This is the N+1 query problem.
   - With `JOIN FETCH`, Hibernate runs **one single SQL `INNER JOIN`** and loads every book together with its category in a single database round-trip.
   - The search methods (`findByTitleContaining...`, `findByAuthorContaining...`) do not use `JOIN FETCH`, so a search result still loads its categories with the extra queries. For a small library this is acceptable.

4. **Native SQL `@Query` with `@Modifying`**
   - Used in `moveBooksToCategory()` when we want a single bulk PostgreSQL `UPDATE` instead of loading every book into Java memory and updating them one by one.

---

## 4. SQL `UPDATE`, `DELETE`, and `JOIN` Examples (9:00 - 12:30)

### `UPDATE` - Always Scope with `WHERE`

An `UPDATE` without a `WHERE` clause overwrites **every row** in the table. Both our SQL script and our repository strictly filter target rows:

```sql
UPDATE books SET available = FALSE WHERE isbn = '978-1259676512';

UPDATE categories SET description = 'Mathematics for computer science'
WHERE category_name = 'Mathematics';
```

(`978-1259676512` is the test book inserted earlier in `sql-examples.sql`, so the sample books are not changed.)

In `BookRepository.moveBooksToCategory()`:

```sql
UPDATE books SET category_id = :newCategoryId WHERE category_id = :oldCategoryId;
```

**Why `@Modifying(flushAutomatically = true, clearAutomatically = true)` matters:**
- `@Modifying` tells Spring Data JPA that this query changes data (`UPDATE`/`DELETE`) rather than returning rows (`SELECT`), and returns the number of affected rows (`int`).
- `flushAutomatically = true` pushes any pending in-memory Hibernate changes to PostgreSQL before running the bulk SQL update.
- `clearAutomatically = true` clears Hibernate's persistence context (1st-level cache) afterward so subsequent Java reads do not see stale `Book` objects pointing to the old `category_id`.

### `DELETE` - `WHERE` Clause & Foreign Key Ordering

A `DELETE` without `WHERE` wipes the entire table. In addition, our schema defines `ON DELETE RESTRICT` on `fk_books_category`, meaning PostgreSQL refuses to delete a category while any book references it:

```sql
DELETE FROM books WHERE isbn = '978-1259676512';

DELETE FROM categories WHERE category_name = 'Mathematics';
```

Order matters: deleting the category only succeeds **after** its referencing book rows are deleted or moved.

### `JOIN` - Combining `books` and `categories`

Because `books` only stores the numeric foreign key `category_id` (preventing redundant category names), we combine the two tables with `JOIN` whenever we show category names to the user.

**`INNER JOIN` (book details with category name):**

```sql
SELECT b.book_id, b.title, b.author, c.category_name
FROM books b
INNER JOIN categories c ON b.category_id = c.category_id
ORDER BY c.category_name, b.title;
```

- Matches each row in `books` with its corresponding row in `categories` where `b.category_id = c.category_id`.
- Returns all 11 books with human-readable category names (`Computer Science`, `Databases`, `Fiction`, `History`, `Programming`).

**`LEFT JOIN` + `GROUP BY` (book counts per category):**

```sql
SELECT c.category_name, COUNT(b.book_id) AS number_of_books
FROM categories c
LEFT JOIN books b ON b.category_id = c.category_id
GROUP BY c.category_name
ORDER BY number_of_books DESC;
```

- Unlike `INNER JOIN`, a `LEFT JOIN` keeps categories that currently have **0 books** in the result set, counting `b.book_id` (not `*`) so empty categories return `0` instead of `1`.

---

## 5. Transactions & ACID Properties (12:30 - 16:30)

### The Business Problem

Suppose a librarian wants to remove a category that still contains books.
- Direct deletion is blocked by both `CategoryService.delete()` and PostgreSQL's `ON DELETE RESTRICT`.
- Therefore, the app provides **"Move books and delete category"**, which requires two separate database writes:
  1. `UPDATE books` to move all books to a target category.
  2. `DELETE FROM categories` to remove the old category.

What if step 1 succeeds, and then step 2 fails (database error, constraint violation, network drop, or runtime exception)? Without a transaction, the books would be silently moved while the old category stays behind - leaving the database in a half-finished state.

### How `@Transactional` Solves It in `CategoryService.java`

```java
@Transactional
public int moveBooksAndDelete(Long categoryId, Long targetCategoryId) {
    if (categoryId.equals(targetCategoryId)) {
        throw new InvalidOperationException("Please choose a different category to move the books to.");
    }
    findById(categoryId);
    findById(targetCategoryId);

    int movedBooks = bookRepository.moveBooksToCategory(categoryId, targetCategoryId);
    categoryRepository.deleteById(categoryId);
    return movedBooks;
}
```

Step-by-step execution inside Spring:
1. Spring opens a database transaction (`BEGIN`) before entering `moveBooksAndDelete()`.
2. Business guards verify the user is not moving a category onto itself and that both category IDs exist.
3. `bookRepository.moveBooksToCategory()` executes the bulk `UPDATE` on `books`.
4. `categoryRepository.deleteById()` executes the `DELETE` on `categories`.
5. If both succeed, Spring executes `COMMIT`. If any runtime exception occurs at any step, Spring automatically executes `ROLLBACK`, undoing the `UPDATE` as well.

### Two-Layer Data Protection (`delete()` vs `ON DELETE RESTRICT`)

```java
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
```

- **Application layer (`CategoryService`)** checks `countBooksInCategory(id)` first to show a clean error message in the UI.
- **Database layer (PostgreSQL)** still enforces `ON DELETE RESTRICT` so even raw SQL or another client cannot orphan books.

### ACID Properties Applied to Our Library System

| Property | Definition | Concrete Example in Our Project |
|---|---|---|
| **Atomicity** | All-or-nothing execution: every statement in a transaction succeeds together, or all are rolled back. | In `moveBooksAndDelete()`, `UPDATE books` and `DELETE categories` succeed together or roll back together. |
| **Consistency** | A transaction moves the database from one valid state to another without violating any constraint. | Primary keys, `UNIQUE` ISBNs, `NOT NULL` titles, and `fk_books_category` always remain valid before and after every write. |
| **Isolation** | Concurrent transactions cannot see each other's uncommitted intermediate changes. | While `moveBooksAndDelete()` is mid-flight, another user loading `/books` will not see partially migrated state until `COMMIT`. |
| **Durability** | Once committed, changes survive server restarts or crashes because PostgreSQL writes them to persistent storage (Write-Ahead Log). | Adding a book or moving a category persists across Spring Boot and PostgreSQL restarts. |

### Pure SQL Transaction Demo (`database/sql-examples.sql`)

```sql
BEGIN;

INSERT INTO categories (category_name, description)
VALUES ('Science Fiction', 'Science fiction novels');

UPDATE books
SET category_id = (SELECT category_id FROM categories WHERE category_name = 'Science Fiction')
WHERE isbn = '978-0451524935';

SELECT b.title, c.category_name
FROM books b JOIN categories c ON b.category_id = c.category_id
WHERE b.isbn = '978-0451524935';

ROLLBACK;
```

- Inside the transaction, the `SELECT ... JOIN` confirms *Nineteen Eighty-Four* now points to *Science Fiction*.
- Running `ROLLBACK` undoes **both** the `UPDATE` and the `INSERT`, leaving `library_db` untouched. Replacing `ROLLBACK` with `COMMIT` would persist both permanently.

---

## 6. Live Demo & Verification Summary (16:30 - 19:00)

Walk through the live app at `http://localhost:8080` (or display the saved screenshots in `screenshots/` as backup):

| Check | Result | Screenshot |
|---|---|---|
| Automated test suite (`./mvnw clean test`) | 10 tests, 0 failures | - (see the Testing section of the README) |
| Home page statistics from PostgreSQL | 11 books (9 available, 2 borrowed), 5 categories | `01-home.png` |
| Books list (`JOIN FETCH`) & search by title / author | Case-insensitive search sorted by title works | `02-books-list.jpeg`, `03-books-search.jpeg` |
| Book detail, Add, Edit, availability toggle, Delete | Full CRUD + status toggle persists in PostgreSQL | `04-book-detail.jpeg`, `05-book-add.jpeg`, `16-book-edit-form.png`, `06-book-availability.jpeg` |
| Validation: empty title & duplicate ISBN | Blocked with clear form/alert messages | `07-book-validation-empty-title.jpeg`, `08-book-validation-duplicate-isbn.jpeg` |
| Categories: list, Add, Edit, Delete empty | Works cleanly | `09-categories-list.jpeg`, `10-category-add.jpeg` |
| Delete category with books | Blocked by `CategoryService.delete()` | `11-category-delete-blocked.jpeg` |
| Move books and delete category (`@Transactional`) | Books reassigned + old category deleted atomically | `12-category-move-and-delete.jpeg` (form), `17-category-move-and-delete-result.png` (result) |
| Error pages (`/books/999` and `/books/abc`) | Clean 404 and 400 pages | `13-error-404.png`, `14-error-400.png` |
| `psql` execution of `database/sql-examples.sql` | All `SELECT`, `INSERT`, `UPDATE`, `DELETE`, `JOIN`, and `ROLLBACK` statements succeed cleanly | `15.1-sql-examples.png` - `15.3-sql-examples.png` |

---

## 7. Wrap-up & Likely Professor Questions (19:00 - 20:00)

### 30-Second Closing Summary

- Our entities map Java classes cleanly to PostgreSQL tables and are verified on startup with `ddl-auto=validate`.
- Spring Data JPA repositories eliminate boilerplate JDBC while supporting derived queries, `JOIN FETCH` for performance, and native `@Modifying` bulk updates.
- Wrapping multi-step database changes in `@Transactional` enforces ACID guarantees - especially atomicity - so the library data can never end up half-updated.

### Likely Questions & Crisp Answers

- **How does `BookRepository` work if it's only an interface with no implementation class?**
  At startup, Spring Data JPA dynamically creates a proxy class implementing the interface, delegates standard CRUD calls to `SimpleJpaRepository`, and parses method names or `@Query` annotations into Hibernate queries.

- **What is the difference between JPQL and Native SQL?**
  JPQL (`SELECT b FROM Book b JOIN FETCH b.category`) references Java entity classes and field names and is database-independent. Native SQL (`nativeQuery = true`) runs raw PostgreSQL syntax directly against table and column names (`books`, `category_id`).

- **Why did you use `JOIN FETCH` in `findAllWithCategory()`?**
  To fetch all books and their categories in a single SQL `INNER JOIN` instead of issuing additional `SELECT` queries for the categories (avoiding the N+1 query problem). Because `@ManyToOne` is eager, without `JOIN FETCH` Hibernate would run up to one extra query per different category.

- **Why does `moveBooksToCategory()` set `flushAutomatically = true` and `clearAutomatically = true` on `@Modifying`?**
  A bulk native SQL `UPDATE` bypasses Hibernate's in-memory entity cache. Flushing first ensures pending changes reach the database before the `UPDATE`, and clearing afterward forces Hibernate to reload fresh state from PostgreSQL rather than returning stale cached objects.

- **Why do you check `existsByIsbnAndIdNot(isbn, id)` instead of `existsByIsbn(isbn)` when editing a book?**
  When editing an existing book without changing its ISBN, `existsByIsbn()` would match the book itself and wrongly block the save. Adding `AndIdNot` checks whether any *other* row already owns that ISBN.

- **Why is `@Transactional` placed on the Service layer (`CategoryService`) instead of the Repository layer?**
  A single business operation often calls multiple repository methods (`moveBooksToCategory()` + `deleteById()`). Putting `@Transactional` on the Service method spans all of those repository calls under one shared database transaction.

- **What happens if someone forgets `WHERE` in an `UPDATE` or `DELETE`?**
  PostgreSQL applies the statement to every row in the table - overwriting all records or deleting all data. That is why every `UPDATE` and `DELETE` in our SQL examples and repository uses an explicit `WHERE` clause, and why testing with `BEGIN` ... `ROLLBACK` is good practice.
