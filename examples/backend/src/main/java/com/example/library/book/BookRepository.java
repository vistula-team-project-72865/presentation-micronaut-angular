package com.example.library.book;

import com.example.library.stats.GenreStats;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface BookRepository extends CrudRepository<Book, Long> {

    // --- Derived queries: Micronaut Data builds the SQL from the METHOD NAME at compile time ---
    // existsByIsbn            -> SELECT TRUE FROM books WHERE isbn = ?
    // existsByIsbnAndIdNotEqual -> ... WHERE isbn = ? AND id <> ?
    // countByAuthorId         -> SELECT COUNT(*) FROM books WHERE author_id = ?
    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNotEqual(String isbn, Long id);

    long countByAuthorId(Long authorId);

    // --- Hand-written SQL ---
    String VIEW_SQL = """
            SELECT b.id, b.title, b.isbn, b.publication_year, b.genre, b.available_copies,
                   b.author_id, a.name AS author_name
            FROM books b
            JOIN authors a ON a.id = b.author_id
            """;

    /**
     * Search with optional filters. A filter that is NULL is ignored:
     * "(:x IS NULL OR column = :x)". CAST tells PostgreSQL the type of a NULL parameter.
     */
    @Query(VIEW_SQL + """
            WHERE (CAST(:title AS TEXT) IS NULL OR b.title ILIKE CONCAT('%', CAST(:title AS TEXT), '%'))
              AND (CAST(:genre AS TEXT) IS NULL OR b.genre = CAST(:genre AS TEXT))
              AND (CAST(:authorId AS BIGINT) IS NULL OR b.author_id = CAST(:authorId AS BIGINT))
              AND (CAST(:available AS BOOLEAN) IS NULL OR (b.available_copies > 0) = CAST(:available AS BOOLEAN))
            ORDER BY b.title
            """)
    List<BookView> search(@Nullable String title,
                          @Nullable String genre,
                          @Nullable Long authorId,
                          @Nullable Boolean available);

    @Query(VIEW_SQL + " WHERE b.id = :id")
    Optional<BookView> findViewById(Long id);

    /** All books of one author, oldest first (books without a year at the end). */
    @Query(VIEW_SQL + " WHERE b.author_id = :authorId ORDER BY b.publication_year NULLS LAST, b.title")
    List<BookView> findViewsByAuthorId(Long authorId);

    /**
     * Atomic decrement: the WHERE clause makes sure we never go below zero, even if two
     * people borrow the last copy at the same moment. Returns the number of updated rows (0 or 1).
     */
    @Query("UPDATE books SET available_copies = available_copies - 1 WHERE id = :id AND available_copies > 0")
    long decrementAvailableCopies(Long id);

    @Query("UPDATE books SET available_copies = available_copies + 1 WHERE id = :id")
    long incrementAvailableCopies(Long id);

    /** Statistics per genre: GROUP BY with aggregate functions. */
    @Query("""
            SELECT b.genre,
                   COUNT(*)                                   AS book_count,
                   COALESCE(SUM(b.available_copies), 0)       AS available_copies,
                   COUNT(*) FILTER (WHERE b.available_copies = 0) AS unavailable_titles
            FROM books b
            GROUP BY b.genre
            ORDER BY book_count DESC, b.genre
            """)
    List<GenreStats> genreStats();
}
