package com.example.library.loan;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;

@Introspected
@Serdeable
public record LoanView(Long id,
                       Long bookId,
                       String bookTitle,
                       String borrowerName,
                       Instant borrowedAt,
                       @Nullable Instant returnedAt) {
}
