package com.example.library.loan;

import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface LoanRepository extends CrudRepository<Loan, Long> {

    long countByBookId(Long bookId);

    String VIEW_SQL = """
            SELECT l.id, l.book_id, b.title AS book_title, l.borrower_name, l.borrowed_at, l.returned_at
            FROM loans l
            JOIN books b ON b.id = l.book_id
            """;

    // Uses the partial index idx_loans_active (WHERE returned_at IS NULL)
    @Query(VIEW_SQL + " WHERE l.returned_at IS NULL ORDER BY l.borrowed_at DESC")
    List<LoanView> findActiveViews();

    @Query(VIEW_SQL + " WHERE l.id = :id")
    Optional<LoanView> findViewById(Long id);

    /** Marks a loan as returned; returns 0 if it was already returned. */
    @Query("UPDATE loans SET returned_at = now() WHERE id = :id AND returned_at IS NULL")
    long markReturned(Long id);
}
