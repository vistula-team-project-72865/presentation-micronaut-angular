package com.example.library.book;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.GeneratedValue;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;

/**
 * Row of the table "books". authorId is the foreign key column author_id -> authors.id.
 * We keep the foreign key as a plain id and write the JOIN ourselves in SQL (see BookRepository),
 * so every query the API runs is visible and explainable.
 */
@MappedEntity("books")
public record Book(@Id @GeneratedValue(GeneratedValue.Type.IDENTITY) @Nullable Long id,
                   String title,
                   String isbn,
                   @Nullable Integer publicationYear,
                   String genre,
                   int availableCopies,
                   Long authorId) {
}
