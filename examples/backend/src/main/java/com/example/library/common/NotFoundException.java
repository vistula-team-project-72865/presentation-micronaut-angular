package com.example.library.common;

/** Thrown when a requested record does not exist. Mapped to 404 by {@link ApiExceptionHandlers}. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String entity, Long id) {
        super(entity + " " + id + " not found");
    }
}
