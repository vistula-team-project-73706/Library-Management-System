# Library Management System

A web application for managing the books and categories of a small library, built with
**Java, Spring Boot, Thymeleaf and PostgreSQL**.

Team Project - IT, Vistula University.
Topic: **From Browser to Database: MVC, Layered Architecture and Relational Databases in Java Web Applications**

## Team members

| Name | Student ID | Main responsibilities |
|---|---|---|
| Aron Palamoottil Biju | 73706 | Project setup, MVC architecture, controllers, services, Thymeleaf pages, integration and testing |
| Jishnu Krishna Menon | 72987 | Database design, PostgreSQL tables, primary and foreign keys, relationships, SQL SELECT and INSERT, database documentation |
| Manuel Vazhakal | 74143 | Spring Data JPA, repositories, SQL UPDATE and DELETE, JOIN examples, transactions and ACID, database integration |

All team members review and test the complete project. Individual contributions can be seen
in the Git commit history and Pull Requests.

## Project description

The application lets a librarian:

- add, view, edit and delete books,
- search books by title or by author,
- organise books into categories,
- mark books as available or borrowed,
- add, edit and delete categories.

The project demonstrates how a request travels from the browser through the
**controller, service and repository layers** to a **relational database**, and back.

## Objectives

- Build a working Java web application using the **MVC pattern** and a **layered architecture**.
- Design a **relational database** with primary keys, a foreign key and a one-to-many relationship.
- Use **SQL** (SELECT, INSERT, UPDATE, DELETE, WHERE, ORDER BY, JOIN) and **transactions**.
- Map Java classes to tables with **Spring Data JPA**.
- Work together on one GitHub repository using branches and Pull Requests.

## Technologies used

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1 | Application framework, embedded Tomcat server |
| Spring MVC | Controllers and request handling |
| Spring Data JPA / Hibernate | Mapping Java objects to database tables |
| Bean Validation | Form validation (`@NotBlank`, `@Size`, ...) |
| Thymeleaf | Server-side HTML templates |
| PostgreSQL | Relational database |
| H2 | In-memory database used only by the automated tests |
| Maven | Build tool and dependency management |
| HTML, CSS | User interface |
| Git, GitHub | Version control and team collaboration |

## Main features

**Books**
- List of all books with ID, title, author, ISBN, category and availability
- Search by title or author
- Book details page
- Add and edit book (with validation)
- Delete book (with confirmation)
- Change availability (available / borrowed)
- Filter books by category

**Categories**
- List of categories with the number of books in each
- Add, edit and delete categories
- A category that still contains books cannot be deleted; its books can first be moved
  to another category (done in one database transaction)

**Validation and error handling**
- Title and author cannot be empty, ISBN format is checked
- ISBN must be unique, category names must be unique
- The chosen category must exist
- Success and error messages after every action
- Error page for missing books/categories (404) and invalid URLs (400)

**REST API (JSON)**

| Method | URL | Description |
|---|---|---|
| GET | `/api/books` | All books (optional `?keyword=...&searchBy=title|author`) |
| GET | `/api/books/{id}` | One book |
| POST | `/api/books` | Create a book (returns `201 Created`) |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Delete a book (returns `204 No Content`) |
| GET | `/api/categories` | All categories with the number of books |
| GET | `/api/categories/{id}` | One category |

Example request:

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Refactoring","author":"Martin Fowler","isbn":"978-0134757599","publicationYear":2018,"available":true,"categoryId":1}'
```

## Application architecture

```
Browser  ->  Controller  ->  Service  ->  Repository  ->  PostgreSQL
         <-  Thymeleaf page  <-          <-             <-
```

| Layer | Package | Responsibility |
|---|---|---|
| Controller | `com.library.controller` | Receives HTTP requests, validates forms, returns pages |
| Service | `com.library.service` | Business rules and transactions |
| Repository | `com.library.repository` | Database access with Spring Data JPA |
| Entity | `com.library.entity` | Java classes mapped to the tables |
| DTO | `com.library.dto` | Form and JSON data objects |

More details: [docs/architecture.md](docs/architecture.md)

## Database structure

Two tables with a **one-to-many** relationship: one category has many books, each book belongs
to one category.

```
categories (category_id PK, category_name UNIQUE, description)
     1
     |
     *
books (book_id PK, title, author, isbn UNIQUE, publication_year, available, category_id FK)
```

More details: [docs/database-design.md](docs/database-design.md)
SQL: [database/schema.sql](database/schema.sql), [database/sql-examples.sql](database/sql-examples.sql)

## Project structure

```
Library-Management-System/
├── src/main/java/com/library/
│   ├── controller/          Web page controllers + exception handler
│   │   └── api/             REST API controllers
│   ├── service/             Business logic
│   ├── repository/          Spring Data JPA repositories
│   ├── entity/              Book, Category
│   ├── dto/                 Form and response objects
│   ├── exception/           Custom exceptions
│   └── LibraryApplication.java
├── src/main/resources/
│   ├── templates/           Thymeleaf pages (books/, categories/, fragments/)
│   ├── static/css/          style.css
│   ├── application.properties
│   ├── schema.sql           Creates the tables on start-up
│   └── data.sql             Sample data
├── src/test/                JUnit tests
├── database/                schema.sql, sql-examples.sql
├── docs/                    architecture.md, database-design.md, presentation notes
├── screenshots/             Screenshots of the application and of pgAdmin / psql
├── presentation/            Final presentation slides (.pptx with speaker notes)
├── application-local.properties.example
├── pom.xml
└── README.md
```

## Installation

### Requirements

- Java JDK 21 (check with `java -version`)
- PostgreSQL 15 or newer, with pgAdmin
- IntelliJ IDEA (or another Java IDE)
- Git

Maven does not need to be installed separately: the project contains the Maven Wrapper
(`mvnw`), and IntelliJ IDEA also has Maven built in.

### PostgreSQL setup

1. Open **pgAdmin** and connect to your local server.
2. Right-click **Databases -> Create -> Database...**, enter `library_db` and click **Save**.

The tables and sample data are created automatically when the application starts.
(You can also create them manually by running `database/schema.sql` in the pgAdmin Query Tool.)

### Local configuration (database password)

The password is **not** stored in Git. In the project root folder (next to `pom.xml`):

1. Copy `application-local.properties.example` and name the copy `application-local.properties`.
2. Write your own PostgreSQL password in it:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_POSTGRES_PASSWORD
```

`application-local.properties` is listed in `.gitignore`, so it is never committed.

## How to run the application

**In IntelliJ IDEA:** open the project folder, wait until Maven has downloaded the
dependencies, then open `src/main/java/com/library/LibraryApplication.java` and click the green
**Run** button.

**From the terminal** (in the project root folder):

```bash
./mvnw spring-boot:run          # macOS / Linux
mvnw.cmd spring-boot:run        # Windows
```

Then open **http://localhost:8080** in the browser.

## GitHub collaboration

The team uses one shared repository:
https://github.com/vistula-team-project-73706/Library-Management-System

Aron created the repository and added Jishnu and Manuel as collaborators
(Settings -> Collaborators -> Add people). Each student uses their own GitHub account.

### Branches

| Branch | Used by | Purpose |
|---|---|---|
| `main` | everyone | Working, tested version of the project |
| `feature/mvc` | Aron | Controllers, services, Thymeleaf pages, README |
| `feature/database` | Jishnu | Tables, SQL, database documentation |
| `feature/jpa` | Manuel | Repositories, JPA, transactions, testing |

### Daily workflow

```bash
# first time only: download the project
git clone https://github.com/vistula-team-project-73706/Library-Management-System.git
cd Library-Management-System

# 1. before starting work: switch to your branch and get the latest main
git checkout feature/your-branch
git pull origin main

# 2. make your changes, then save them in a commit
git add .
git commit -m "Describe the changes"

# 3. upload the branch to GitHub
git push origin feature/your-branch
```

Then:

4. On GitHub, open a **Pull Request** from your branch into `main`.
5. Another team member reviews the changes ("Files changed" tab) and leaves comments if needed.
6. After approval, the Pull Request is merged into `main`.

### Pull Request or direct push?

- Use a **Pull Request** for every change to the code, the database files or the documentation.
  Someone else checks the change before it reaches `main`, so `main` always works.
- Never push directly to `main`. Never commit `application-local.properties` or passwords.

### What happens if two people edit the same file?

Git can combine changes in **different parts** of the same file automatically.
If two people change **the same lines**, Git cannot decide which version is correct and
reports a **merge conflict** when you run `git pull origin main` (or GitHub shows
"This branch has conflicts" on the Pull Request).

How to resolve a simple conflict:

1. Run `git pull origin main` on your branch. Git lists the files with conflicts.
2. Open the file. Git marks the conflict like this:

   ```
   <<<<<<< HEAD
   your version of the lines
   =======
   the version from main
   >>>>>>> main
   ```

3. Edit the file so it contains the correct final text and delete the three marker lines
   (`<<<<<<<`, `=======`, `>>>>>>>`). IntelliJ IDEA can also do this with
   *Git -> Resolve Conflicts*.
4. Check that the project still compiles and the tests pass: `./mvnw test`
5. Save the result:

   ```bash
   git add .
   git commit -m "Resolve merge conflict with main"
   git push origin feature/your-branch
   ```

To avoid conflicts: pull `main` often, keep each Pull Request small, and tell the team
which files you are working on.

## Screenshots

Screenshots of the running application (PostgreSQL 16, `library_db`) are stored in the
[screenshots](screenshots/) folder.

![Home page](screenshots/01-home.png)

**Application pages**

| Page | Screenshot |
|---|---|
| Home page | [01-home.png](screenshots/01-home.png) |
| Books list | [02-books-list.jpeg](screenshots/02-books-list.jpeg) |
| Search by author | [03-books-search.jpeg](screenshots/03-books-search.jpeg) |
| Book details | [04-book-detail.jpeg](screenshots/04-book-detail.jpeg) |
| Add book | [05-book-add.jpeg](screenshots/05-book-add.jpeg) |
| Edit book | [16-book-edit-form.png](screenshots/16-book-edit-form.png) |
| Mark as borrowed | [06-book-availability.jpeg](screenshots/06-book-availability.jpeg) |
| Validation: empty title | [07-book-validation-empty-title.jpeg](screenshots/07-book-validation-empty-title.jpeg) |
| Validation: duplicate ISBN | [08-book-validation-duplicate-isbn.jpeg](screenshots/08-book-validation-duplicate-isbn.jpeg) |
| Categories list | [09-categories-list.jpeg](screenshots/09-categories-list.jpeg) |
| Add category | [10-category-add.jpeg](screenshots/10-category-add.jpeg) |
| Deleting a category with books is blocked | [11-category-delete-blocked.jpeg](screenshots/11-category-delete-blocked.jpeg) |
| Move books and delete category (form) | [12-category-move-and-delete.jpeg](screenshots/12-category-move-and-delete.jpeg) |
| Move books and delete category (result) | [17-category-move-and-delete-result.png](screenshots/17-category-move-and-delete-result.png) |
| Error 404 (`/books/999`) | [13-error-404.png](screenshots/13-error-404.png) |
| Error 400 (`/books/abc`) | [14-error-400.png](screenshots/14-error-400.png) |

**Database**

| What | Screenshot |
|---|---|
| Tables in pgAdmin | [pgadmin-tables.png](screenshots/pgadmin-tables.png) |
| Data of the books table | [pgadmin-books-data.png](screenshots/pgadmin-books-data.png) |
| INNER JOIN books and categories | [pgadmin-join-query.png](screenshots/pgadmin-join-query.png) |
| Foreign key blocks deleting a category | [pgadmin-fk-error.png](screenshots/pgadmin-fk-error.png) |
| `database/sql-examples.sql` run with psql | [15.1](screenshots/15.1-sql-examples.png), [15.2](screenshots/15.2-sql-examples.png), [15.3](screenshots/15.3-sql-examples.png) |

## Testing

Automated tests are in `src/test/java`:

| Test class | Type | What it checks |
|---|---|---|
| `BookServiceTest` | Unit test (JUnit 5 + Mockito) | Saving a book, duplicate ISBN, missing category, missing book, changing availability |
| `LibraryIntegrationTest` | Spring Boot test with H2 | Saving a book with its category, search by title and author, duplicate ISBN, deleting a category with books, moving books in one transaction |

Run the tests:

```bash
./mvnw test
```

The tests use an in-memory H2 database, so they do not need PostgreSQL and do not change `library_db`.

Result of `./mvnw clean test` (8 December 2026): **10 tests run, 0 failures, 0 errors**
(5 in `BookServiceTest`, 5 in `LibraryIntegrationTest`).

### Manual tests

The application was tested by hand on PostgreSQL 16 with the database `library_db`
(8 December 2026). The browser tests were done by Manuel Vazhakal, the database tests in
pgAdmin by Jishnu Krishna Menon (see also [docs/database-presentation.md](docs/database-presentation.md)).
Aron Palamoottil Biju ran the final check of all pages, the book and category CRUD and the JSON API.

| Check | Result | Screenshot |
|---|---|---|
| Application starts, tables are created, Hibernate validation passes | Passed | - |
| Home page shows the number of books and categories | Passed | 01 |
| Books list shows the sample books | Passed | 02 |
| Search by title and by author | Passed | 03 |
| View one book | Passed | 04 |
| Add a book | Passed | 05 |
| Mark a book as borrowed / available | Passed | 06 |
| Empty title shows an error | Passed | 07 |
| Existing ISBN shows an error | Passed | 08 |
| Add a category | Passed | 10 |
| Deleting a category with books shows an error | Passed | 11 |
| Moving the books and deleting the category works | Passed | 12, 17 |
| `/books/999` shows a 404 page, `/books/abc` shows a 400 page | Passed | 13, 14 |
| Foreign key, UNIQUE and NOT NULL constraints in PostgreSQL | Passed | pgadmin-fk-error |
| All statements in `database/sql-examples.sql` | Passed | 15.1 - 15.3 |
| Edit and delete a book | Passed | 16 |
| Edit a category, delete an empty category | Passed | - |
| `GET /api/books` returns JSON (also search and 404 for a missing book) | Passed | - |

## Project limitations

- No login or user roles: everyone who opens the application can change data.
- No borrowing history: a book is only marked as available or borrowed.
- One book has exactly one category.
- No pagination: all books are shown on one page, which is fine for a small library.
- The application is intended to run locally.

## References

- Spring Boot documentation: https://docs.spring.io/spring-boot/
- Spring Data JPA documentation: https://docs.spring.io/spring-data/jpa/reference/
- Thymeleaf documentation: https://www.thymeleaf.org/documentation.html
- PostgreSQL documentation: https://www.postgresql.org/docs/
- Jakarta Bean Validation: https://beanvalidation.org/
