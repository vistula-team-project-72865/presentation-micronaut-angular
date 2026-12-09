package com.example.library.loan;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Serdeable
public record BorrowRequest(@NotBlank(message = "borrowerName is required") @Size(max = 100) String borrowerName) {
}
