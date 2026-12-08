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
├── docs/                    architecture.md, database-design.md
├── screenshots/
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

One shared repository: `Library-Management-System`.

```bash
# first time
git clone REPOSITORY_URL
cd Library-Management-System

# before starting work
git checkout main
git pull origin main
git checkout -b feature/your-branch      # or: git checkout feature/your-branch

# after finishing a piece of work
git add .
git commit -m "Describe the changes"
git push -u origin feature/your-branch
```

Then open a **Pull Request** on GitHub, ask a team member to review it, and merge it into `main`
after approval. Branches used: `feature/mvc`, `feature/database`, `feature/jpa`.

## Screenshots

Screenshots of the running application are stored in the [screenshots](screenshots/) folder.

| Page | Screenshot |
|---|---|
| Home page | `screenshots/home.png` |
| Books list | `screenshots/books.png` |
| Add / edit book | `screenshots/book-form.png` |
| Book details | `screenshots/book-details.png` |
| Categories | `screenshots/categories.png` |
| Validation errors | `screenshots/validation.png` |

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

### Manual test checklist

- [ ] Application starts and connects to PostgreSQL
- [ ] Home page shows the number of books and categories
- [ ] Books list shows the sample books
- [ ] Add a book; empty title/author shows an error
- [ ] Add a book with an existing ISBN shows an error
- [ ] Edit and delete a book
- [ ] Search by title and by author
- [ ] Mark a book as borrowed / available
- [ ] Add, edit and delete a category
- [ ] Deleting a category with books shows an error; moving the books and deleting works
- [ ] `/books/999` shows a 404 error page, `/books/abc` shows a 400 error page
- [ ] `GET /api/books` returns JSON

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
