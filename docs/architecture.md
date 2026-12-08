# Application Architecture

## 1. Overview

The Library Management System is a **monolithic Spring Boot web application**.
The browser talks to the application over HTTP, the application renders HTML pages with
Thymeleaf, and all data is stored in a PostgreSQL database.

```
Browser (HTML form / link)
   |
   |  HTTP request (GET or POST)
   v
Controller      com.library.controller      receives the request, validates input, chooses the page
   |
   v
Service         com.library.service         business rules (unique ISBN, category must exist, ...)
   |
   v
Repository      com.library.repository      reads and writes data with Spring Data JPA
   |
   |  SQL (through Hibernate and the PostgreSQL JDBC driver)
   v
PostgreSQL      library_db                  tables: categories, books
```

The answer goes back the same way: the repository returns Java objects, the service returns
them to the controller, the controller puts them into the `Model`, and Thymeleaf turns the
template into HTML that is sent to the browser.

## 2. Packages

| Package | Contents | Responsibility |
|---|---|---|
| `controller` | `HomeController`, `BookController`, `CategoryController`, `GlobalExceptionHandler` | Handle browser requests and return Thymeleaf pages |
| `controller.api` | `BookApiController`, `CategoryApiController`, `ApiExceptionHandler` | Small REST API that returns JSON |
| `service` | `BookService`, `CategoryService` | Business logic and transactions |
| `repository` | `BookRepository`, `CategoryRepository` | Database access (Spring Data JPA) |
| `entity` | `Book`, `Category` | Java classes mapped to database tables |
| `dto` | `BookForm`, `CategoryForm`, `BookResponse`, `CategoryResponse` | Data sent between the browser and the application |
| `exception` | `ResourceNotFoundException`, `InvalidOperationException` | Errors with a clear message for the user |

## 3. Responsibility of each layer

**Controller** - knows about HTTP: URLs, request parameters, forms, redirects and which page to show.
It does not contain business rules. Example: `BookController.addBook()` checks the validation
result, calls `bookService.create(...)` and redirects to the details page.

**Service** - contains the rules of the library. Example: `BookService.create()` checks that the
ISBN is not used yet and that the chosen category exists. Methods that change data are marked
with `@Transactional`.

**Repository** - only talks to the database. Spring Data JPA generates the implementation from
the interface. Example: `findByTitleContainingIgnoreCaseOrderByTitleAsc(String title)` becomes
an SQL `SELECT ... WHERE LOWER(title) LIKE ... ORDER BY title`.

**Database** - stores the data and protects it with constraints (primary keys, foreign key,
`UNIQUE`, `NOT NULL`).

Because every layer has one job, a change in one place does not break the others, and each
layer can be tested separately (see `BookServiceTest`, which tests the service with mocked
repositories).

## 4. Example: adding a new book

1. The user fills in the form on `/books/new` and clicks **Save**.
   The browser sends `POST /books` with the form fields.
2. `BookController.addBook()` receives the data in a `BookForm` object (`@ModelAttribute`).
   `@Valid` checks the annotations, e.g. `@NotBlank` on the title.
   If something is wrong, the same form is shown again with error messages.
3. The controller calls `BookService.create(form)`.
4. The service checks that the ISBN is unique and loads the category with
   `CategoryRepository.findById()`. It then creates a `Book` entity.
5. `BookRepository.save(book)` - Hibernate generates
   `INSERT INTO books (title, author, isbn, publication_year, available, category_id) VALUES (...)`.
6. PostgreSQL saves the row and generates the new `book_id`.
7. The controller redirects the browser to `/books/{id}` (Post/Redirect/Get pattern), and a
   success message is shown on the details page rendered by Thymeleaf.

## 5. MVC vs layered architecture

- **MVC** describes how the *web part* is organised:
  **Model** = the data given to the page (`Model` object, entities/DTOs),
  **View** = Thymeleaf templates in `templates/`,
  **Controller** = classes with `@Controller`.
- **Layered architecture** describes how the *whole application* is split:
  controller -> service -> repository -> database.

MVC is used inside the top (presentation) layer of the layered architecture.

## 6. Entity vs DTO

- An **entity** (`Book`, `Category`) is mapped to a database table with JPA annotations.
- A **DTO** (`BookForm`, `BookResponse`) only carries data between the browser and the application.

`BookForm` contains only the fields the user may type in and the validation rules.
The user can, for example, not send a `book_id`. `BookResponse` returns the category *name*
as text instead of the whole `Category` object.

## 7. Server-rendered pages vs REST JSON API

| | Thymeleaf pages (`/books`) | REST API (`/api/books`) |
|---|---|---|
| Annotation | `@Controller` | `@RestController` |
| Returns | name of an HTML template | JSON data |
| Used by | a person in a browser | another program (JavaScript, mobile app, Postman) |
| Errors | error page / messages in the form | HTTP status code + JSON (`400`, `404`, `409`) |

Both use the **same services**, so the business rules are written only once.

## 8. GET vs POST

- **GET** reads data and must not change anything (`GET /books`, `GET /books/5`, search).
  Parameters are visible in the URL: `/books?keyword=java&searchBy=title`.
- **POST** sends data that changes something (add, edit, delete, change availability).
  The form fields are sent in the request body.

HTML forms only support GET and POST, so delete uses `POST /books/{id}/delete`.
The REST API uses the proper `PUT` and `DELETE` methods.

## 9. Dependency injection

Classes do not create their own dependencies with `new`. Spring creates one object of every
`@Controller`, `@Service` and repository and passes them in through the constructor:

```java
public BookService(BookRepository bookRepository, CategoryRepository categoryRepository) {
    this.bookRepository = bookRepository;
    this.categoryRepository = categoryRepository;
}
```

This keeps classes loosely connected, and in tests we can pass in mock repositories instead
of real ones.

## 10. Transactions

`CategoryService.moveBooksAndDelete()` is marked with `@Transactional`. It runs two SQL
statements:

```sql
UPDATE books SET category_id = :newCategoryId WHERE category_id = :oldCategoryId;
DELETE FROM categories WHERE category_id = :oldCategoryId;
```

Both statements are one transaction: if the `DELETE` fails, the `UPDATE` is rolled back as
well (atomicity), so the books are never left in an inconsistent state.

Spring starts the transaction when the method is called. If the method finishes normally,
Spring sends `COMMIT`; if a runtime exception is thrown, Spring sends `ROLLBACK`.
`@Transactional` is placed on the service method and not on the repository, because one
business operation uses several repository calls that must succeed or fail together.

### ACID

A database transaction has four properties, called ACID:

| Property | Meaning | Example in this project |
|---|---|---|
| **Atomicity** | All statements of a transaction are saved, or none of them. | `moveBooksAndDelete()`: the `UPDATE` of the books and the `DELETE` of the category are saved together or rolled back together. |
| **Consistency** | A transaction takes the database from one valid state to another; no constraint is broken. | Primary keys, `UNIQUE` ISBN, `NOT NULL` columns and the foreign key `fk_books_category` are always valid after every change. |
| **Isolation** | Transactions running at the same time do not see each other's unfinished changes. | While books are being moved, another user opening `/books` sees the old state until `COMMIT` (PostgreSQL default level: READ COMMITTED). |
| **Durability** | After `COMMIT`, the change is permanent, even after a crash or restart. | PostgreSQL writes every committed change to its write-ahead log (WAL) on disk; a new book is still there after restarting the app and the database. |

The same idea can be shown in plain SQL with `BEGIN` ... `ROLLBACK` (section 8 of
[`../database/sql-examples.sql`](../database/sql-examples.sql)).
More details: [`jpa-presentation.md`](jpa-presentation.md).

## 11. Error handling

| Situation | Web pages | REST API |
|---|---|---|
| Empty title / author, wrong ISBN format | form is shown again with field errors | `400 Bad Request` + field errors |
| Duplicate ISBN, category that does not exist | error message above the form | `409 Conflict` |
| Book or category ID does not exist | error page with status 404 | `404 Not Found` |
| ID is not a number (`/books/abc`) | error page with status 400 | `400 Bad Request` |
| Delete a category that still has books | error message on the categories page | - |
