package com.example.library.common;

/** Thrown when a request conflicts with the current data (duplicate ISBN, no copies left, ...). Mapped to 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
