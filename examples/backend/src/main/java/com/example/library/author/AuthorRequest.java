package com.example.library.author;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** JSON body for POST/PUT /api/authors. The client never sends the id. */
@Serdeable
public record AuthorRequest(
        @NotBlank(message = "name is required") @Size(max = 120) String name,
        @Nullable @Size(max = 80) String country,
        @Nullable @Min(1000) @Max(2100) Integer birthYear) {
}
