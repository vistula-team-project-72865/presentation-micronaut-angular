package com.example.library.stats;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;

@Introspected
@Serdeable
public record GenreStats(String genre, long bookCount, long availableCopies, long unavailableTitles) {
}
