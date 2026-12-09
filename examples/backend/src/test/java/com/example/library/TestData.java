package com.example.library;

import com.example.library.author.AuthorRequest;
import com.example.library.book.BookRequest;
import com.example.library.book.Genre;

import java.util.concurrent.atomic.AtomicInteger;

/** Helpers that create unique test data, so tests do not depend on each other. */
final class TestData {

    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    private TestData() {
    }

    // 13 digits, e.g. "9123456789001" – matches the @Pattern and fits VARCHAR(17)
    static String uniqueIsbn() {
        long n = (System.currentTimeMillis() % 1_000_000_000L) * 1000 + SEQ.incrementAndGet() % 1000;
        return String.format("9%012d", n);
    }

    static AuthorRequest author(String name) {
        return new AuthorRequest(name, "Poland", 1900);
    }

    static BookRequest book(String title, Long authorId, int copies) {
        return new BookRequest(title, uniqueIsbn(), 2001, Genre.POETRY, copies, authorId);
    }
}
