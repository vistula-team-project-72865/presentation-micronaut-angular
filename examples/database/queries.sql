-- Practical SQL examples for the Library Catalogue (PostgreSQL).
-- The schema is created by the Flyway migrations in
-- examples/backend/src/main/resources/db/migration (V1, V2, V3).
-- Run: psql "$DATABASE_URL" -f queries.sql

-- 1. JOIN: every book with its author (what GET /api/books returns)
SELECT b.id, b.title, a.name AS author, b.genre, b.available_copies
FROM books b
JOIN authors a ON a.id = b.author_id
ORDER BY b.title;

-- 2. LEFT JOIN + GROUP BY: number of books per author (authors without books show 0)
SELECT a.name, COUNT(b.id) AS book_count
FROM authors a
LEFT JOIN books b ON b.author_id = a.id
GROUP BY a.id, a.name
ORDER BY book_count DESC, a.name;

-- 3. Aggregates per genre, including a FILTER clause (GET /api/stats/genres)
SELECT genre,
       COUNT(*)                                       AS titles,
       SUM(available_copies)                          AS copies_available,
       COUNT(*) FILTER (WHERE available_copies = 0)   AS titles_with_no_copies
FROM books
GROUP BY genre
ORDER BY titles DESC;

-- 4. Optional filters in ONE query (same idea as BookRepository.search)
--    NULL means "no filter": here genre = NOVEL, title and availability not filtered
SELECT b.title, b.genre, b.available_copies
FROM books b
WHERE (CAST(NULL AS TEXT) IS NULL OR b.title ILIKE '%' || CAST(NULL AS TEXT) || '%')
  AND (CAST('NOVEL' AS TEXT) IS NULL OR b.genre = 'NOVEL')
ORDER BY b.title;

-- 5. Active loans with book titles (3-table relationship: authors -> books -> loans)
SELECT l.id, b.title, a.name AS author, l.borrower_name, l.borrowed_at
FROM loans l
JOIN books b   ON b.id = l.book_id
JOIN authors a ON a.id = b.author_id
WHERE l.returned_at IS NULL
ORDER BY l.borrowed_at DESC;

-- 6. Transaction: borrow a copy of "Emma" – both statements succeed or neither does
BEGIN;
UPDATE books SET available_copies = available_copies - 1
WHERE isbn = '978-0141439587' AND available_copies > 0;
INSERT INTO loans (book_id, borrower_name)
SELECT id, 'SQL Demo' FROM books WHERE isbn = '978-0141439587';
ROLLBACK;   -- undo the demo; use COMMIT to keep it

-- 7. Constraints protect the data even without the Java code
--    (each statement fails; run them one by one to see the error)
-- INSERT INTO books (title, isbn, genre, author_id) VALUES ('X', '978-0141439518', 'NOVEL', 1);   -- UNIQUE isbn
-- INSERT INTO books (title, isbn, genre, author_id) VALUES ('X', '111-1111111111', 'NOVEL', 999); -- FOREIGN KEY
-- DELETE FROM authors WHERE name = 'Jane Austen';                                                -- ON DELETE RESTRICT
-- UPDATE books SET available_copies = -1 WHERE id = 1;                                          -- CHECK >= 0

-- 8. Migration history recorded by Flyway
SELECT version, description, installed_on, success
FROM flyway_schema_history
ORDER BY installed_rank;

-- 9. Query plan for "active loans" (on tables this small PostgreSQL may still choose a sequential scan;
--    the partial index idx_loans_active pays off when the loan history grows)
EXPLAIN SELECT * FROM loans WHERE book_id = 4 AND returned_at IS NULL;
