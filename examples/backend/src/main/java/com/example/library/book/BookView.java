package com.example.library.book;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;

/** What the API returns for a book: the row plus the author's name from a JOIN. */
@Introspected
@Serdeable
public record BookView(Long id,
                       String title,
                       String isbn,
                       @Nullable Integer publicationYear,
                       String genre,
                       int availableCopies,
                       Long authorId,
                       String authorName) {
}
