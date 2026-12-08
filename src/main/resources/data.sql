-- Sample data. Runs on every start, but ON CONFLICT DO NOTHING
-- skips rows that already exist, so nothing is duplicated.

INSERT INTO categories (category_name, description) VALUES
    ('Programming',      'Books about programming languages and software development'),
    ('Databases',        'Relational databases, SQL and data modelling'),
    ('Computer Science', 'Algorithms, data structures and theory'),
    ('Fiction',          'Novels and short stories'),
    ('History',          'World and European history')
ON CONFLICT (category_name) DO NOTHING;

INSERT INTO books (title, author, isbn, publication_year, available, category_id) VALUES
    ('Effective Java', 'Joshua Bloch', '978-0134685991', 2018, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Programming')),
    ('Clean Code', 'Robert C. Martin', '978-0132350884', 2008, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Programming')),
    ('Head First Java', 'Kathy Sierra, Bert Bates', '978-1491910771', 2022, FALSE,
        (SELECT category_id FROM categories WHERE category_name = 'Programming')),
    ('Spring Boot in Action', 'Craig Walls', '978-1617292545', 2015, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Programming')),
    ('Database System Concepts', 'Abraham Silberschatz', '978-0078022159', 2019, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Databases')),
    ('Learning SQL', 'Alan Beaulieu', '978-1492057611', 2020, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Databases')),
    ('PostgreSQL: Up and Running', 'Regina Obe, Leo Hsu', '978-1491963418', 2017, FALSE,
        (SELECT category_id FROM categories WHERE category_name = 'Databases')),
    ('Introduction to Algorithms', 'Thomas H. Cormen', '978-0262046305', 2022, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Computer Science')),
    ('Nineteen Eighty-Four', 'George Orwell', '978-0451524935', 1949, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Fiction')),
    ('The Hobbit', 'J.R.R. Tolkien', '978-0547928227', 1937, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'Fiction')),
    ('Sapiens', 'Yuval Noah Harari', '978-0062316097', 2015, TRUE,
        (SELECT category_id FROM categories WHERE category_name = 'History'))
ON CONFLICT (isbn) DO NOTHING;
