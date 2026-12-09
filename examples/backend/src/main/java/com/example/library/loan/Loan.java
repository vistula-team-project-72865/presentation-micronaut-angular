package com.example.library.loan;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.GeneratedValue;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;

import java.time.Instant;

/** Row of the table "loans" (added by migration V3). returnedAt is NULL while the book is still borrowed. */
@MappedEntity("loans")
public record Loan(@Id @GeneratedValue(GeneratedValue.Type.IDENTITY) @Nullable Long id,
                   Long bookId,
                   String borrowerName,
                   Instant borrowedAt,
                   @Nullable Instant returnedAt) {
}
