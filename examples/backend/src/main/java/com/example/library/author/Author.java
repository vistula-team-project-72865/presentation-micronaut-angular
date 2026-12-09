package com.example.library.author;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.GeneratedValue;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;

/**
 * Row of the table "authors". Column names come from the default naming strategy:
 * birthYear -> birth_year.
 */
@MappedEntity("authors")
public record Author(@Id @GeneratedValue(GeneratedValue.Type.IDENTITY) @Nullable Long id,
                     String name,
                     @Nullable String country,
                     @Nullable Integer birthYear) {
}
