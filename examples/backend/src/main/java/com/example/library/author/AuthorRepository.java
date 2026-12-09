package com.example.library.author;

import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

/**
 * Micronaut Data generates the implementation of this interface at COMPILE time.
 * CrudRepository gives save/findById/findAll/update/deleteById; the @Query methods
 * use our own SQL.
 */
@JdbcRepository(dialect = Dialect.POSTGRES)
public interface AuthorRepository extends CrudRepository<Author, Long> {

    String VIEW_SQL = """
            SELECT a.id, a.name, a.country, a.birth_year, COUNT(b.id) AS book_count
            FROM authors a
            LEFT JOIN books b ON b.author_id = a.id
            """;

    // LEFT JOIN keeps authors without books (book_count = 0)
    @Query(VIEW_SQL + " GROUP BY a.id ORDER BY a.name")
    List<AuthorView> findAllViews();

    @Query(VIEW_SQL + " WHERE a.id = :id GROUP BY a.id")
    Optional<AuthorView> findViewById(Long id);
}
