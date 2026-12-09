package com.example.library.author;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;

/** Author + number of books, produced by a SQL LEFT JOIN ... GROUP BY (see AuthorRepository). */
@Introspected
@Serdeable
public record AuthorView(Long id,
                         String name,
                         @Nullable String country,
                         @Nullable Integer birthYear,
                         long bookCount) {
}
