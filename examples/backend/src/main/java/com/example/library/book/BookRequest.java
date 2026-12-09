package com.example.library.book;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** JSON body for POST/PUT /api/books. Validation runs before the controller method is called. */
@Serdeable
public record BookRequest(
        @NotBlank(message = "title is required") @Size(max = 200) String title,
        @NotBlank(message = "isbn is required")
        @Pattern(regexp = "^[0-9][0-9-]{8,15}[0-9Xx]$", message = "isbn must contain 10-17 digits or dashes")
        String isbn,
        @Nullable @Min(1000) @Max(2100) Integer publicationYear,
        @NotNull(message = "genre is required") Genre genre,
        @NotNull @PositiveOrZero(message = "availableCopies must be 0 or more") Integer availableCopies,
        @NotNull(message = "authorId is required") Long authorId) {
}
