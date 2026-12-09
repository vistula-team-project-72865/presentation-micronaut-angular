package com.example.library.common;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;
import java.util.Map;

/**
 * The single JSON error format returned by the whole API, e.g.
 * {"status":404,"error":"Not Found","message":"Book 99 not found","path":"/api/books/99","timestamp":"..."}
 */
@Serdeable
public record ApiError(int status,
                       String error,
                       String message,
                       String path,
                       Instant timestamp,
                       @Nullable Map<String, String> fieldErrors) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(status, error, message, path, Instant.now(), null);
    }
}
