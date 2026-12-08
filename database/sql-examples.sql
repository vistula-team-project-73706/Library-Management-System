-- =============================================================
-- SQL examples for the Library Management System
-- Run them in pgAdmin: right-click library_db -> Query Tool,
-- select one statement and press F5 (Execute).
-- =============================================================


-- -------------------------------------------------------------
-- 1. SELECT - read data
-- -------------------------------------------------------------

-- All columns of all books
SELECT * FROM books;

-- Only some columns
SELECT title, author, publication_year FROM books;


-- -------------------------------------------------------------
-- 2. WHERE - filter rows
-- -------------------------------------------------------------

-- Books that are available
SELECT title, author FROM books WHERE available = TRUE;

-- Books published after 2015
SELECT title, publication_year FROM books WHERE publication_year > 2015;

-- Books whose title contains "java" (ILIKE = case-insensitive LIKE)
SELECT title FROM books WHERE title ILIKE '%java%';


-- -------------------------------------------------------------
-- 3. ORDER BY - sort the result
-- -------------------------------------------------------------

-- Newest books first
SELECT title, publication_year FROM books ORDER BY publication_year DESC;

-- Alphabetical by author, then by title
SELECT author, title FROM books ORDER BY author ASC, title ASC;


-- -------------------------------------------------------------
-- 4. INSERT - add new rows
-- -------------------------------------------------------------

INSERT INTO categories (category_name, description)
VALUES ('Mathematics', 'Discrete mathematics, algebra and statistics');

INSERT INTO books (title, author, isbn, publication_year, available, category_id)
VALUES ('Discrete Mathematics and Its Applications', 'Kenneth H. Rosen', '978-1259676512', 2018, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Mathematics'));


-- -------------------------------------------------------------
-- 5. UPDATE - change existing rows
-- Always use WHERE, otherwise EVERY row is changed!
-- -------------------------------------------------------------

-- Mark one book as borrowed
UPDATE books SET available = FALSE WHERE isbn = '978-1259676512';

-- Change the description of a category
UPDATE categories SET description = 'Mathematics for computer science'
WHERE category_name = 'Mathematics';


-- -------------------------------------------------------------
-- 6. DELETE - remove rows
-- Always use WHERE, otherwise EVERY row is deleted!
-- -------------------------------------------------------------

DELETE FROM books WHERE isbn = '978-1259676512';

-- This fails while the category still has books (foreign key, ON DELETE RESTRICT).
-- Here it works, because we just deleted its only book.
DELETE FROM categories WHERE category_name = 'Mathematics';


-- -------------------------------------------------------------
-- 7. JOIN - combine the two tables
-- -------------------------------------------------------------

-- INNER JOIN: each book together with its category name
SELECT b.book_id, b.title, b.author, c.category_name
FROM books b
INNER JOIN categories c ON b.category_id = c.category_id
ORDER BY c.category_name, b.title;

-- LEFT JOIN + GROUP BY: number of books in every category,
-- including categories that have no books (count = 0)
SELECT c.category_name, COUNT(b.book_id) AS number_of_books
FROM categories c
LEFT JOIN books b ON b.category_id = c.category_id
GROUP BY c.category_name
ORDER BY number_of_books DESC;


-- -------------------------------------------------------------
-- 8. Transaction - several statements as one unit (ACID)
-- Either both statements are saved (COMMIT) or none (ROLLBACK).
-- -------------------------------------------------------------

BEGIN;

INSERT INTO categories (category_name, description)
VALUES ('Science Fiction', 'Science fiction novels');

UPDATE books
SET category_id = (SELECT category_id FROM categories WHERE category_name = 'Science Fiction')
WHERE isbn = '978-0451524935';

-- Check the result before deciding
SELECT b.title, c.category_name
FROM books b JOIN categories c ON b.category_id = c.category_id
WHERE b.isbn = '978-0451524935';

-- Undo both changes. Replace ROLLBACK with COMMIT to keep them.
ROLLBACK;
