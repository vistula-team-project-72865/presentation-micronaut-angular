package com.example.library;

import com.example.library.book.BookRequest;
import com.example.library.book.BookView;
import com.example.library.book.Genre;
import com.example.library.common.ApiError;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * API integration tests: real HTTP requests -> controller -> service -> repository -> PostgreSQL
 * (started by Micronaut Test Resources). The Flyway migrations V1-V3 run before the tests.
 */
@MicronautTest(transactional = false)
class BookApiTest {

    @Inject
    LibraryClient client;

    @Inject
    @Client("/")
    HttpClient http; // low-level client, used to send deliberately invalid JSON

    private Long newAuthorId() {
        return client.createAuthor(TestData.author("Book Test Author " + System.nanoTime())).body().id();
    }

    @Test
    void listReturnsSeededBooksWithAuthorNames() {
        List<BookView> books = client.searchBooks(null, null, null, null);
        assertTrue(books.size() >= 9);
        BookView pride = books.stream().filter(b -> b.title().equals("Pride and Prejudice")).findFirst().orElseThrow();
        assertEquals("Jane Austen", pride.authorName()); // comes from the SQL JOIN
    }

    @Test
    void filtersCanBeCombined() {
        List<BookView> byTitle = client.searchBooks("pride", null, null, null);
        assertTrue(byTitle.stream().allMatch(b -> b.title().toLowerCase().contains("pride")));
        assertTrue(byTitle.size() >= 1);

        List<BookView> historical = client.searchBooks(null, Genre.HISTORICAL, null, null);
        assertTrue(historical.stream().allMatch(b -> b.genre().equals("HISTORICAL")));
        assertTrue(historical.size() >= 2);

        List<BookView> unavailable = client.searchBooks(null, null, null, false);
        assertTrue(unavailable.stream().allMatch(b -> b.availableCopies() == 0));
        assertTrue(unavailable.stream().anyMatch(b -> b.title().equals("The Brothers Karamazov")));
    }

    @Test
    void fullCrudLifecycle() {
        Long authorId = newAuthorId();

        // CREATE -> 201 + Location
        HttpResponse<BookView> created = client.createBook(TestData.book("Test Book", authorId, 2));
        assertEquals(HttpStatus.CREATED, created.getStatus());
        BookView book = created.body();
        assertNotNull(book.id());
        assertEquals("/api/books/" + book.id(), created.getHeaders().get("Location"));

        // READ
        assertEquals("Test Book", client.getBook(book.id()).title());

        // UPDATE
        BookRequest changed = new BookRequest("Test Book (2nd ed.)", book.isbn(), 2002, Genre.NOVEL, 5, authorId);
        BookView updated = client.updateBook(book.id(), changed);
        assertEquals("Test Book (2nd ed.)", updated.title());
        assertEquals(5, updated.availableCopies());

        // DELETE -> 204, then GET -> 404
        assertEquals(HttpStatus.NO_CONTENT, client.deleteBook(book.id()).getStatus());
        // Note: the DECLARATIVE client returns null for 404 (it means "no such resource"),
        // so we use the low-level client, which throws HttpClientResponseException.
        assertNull(client.getBook(book.id()));
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> http.toBlocking().exchange("/api/books/" + book.id(), BookView.class));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void missingBookReturns404WithJsonError() {
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> http.toBlocking().exchange("/api/books/999999", BookView.class));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
        ApiError error = e.getResponse().getBody(ApiError.class).orElseThrow();
        assertEquals("Book 999999 not found", error.message());
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() {
        Map<String, Object> invalid = Map.of("title", "", "isbn", "abc", "genre", "NOVEL",
                "availableCopies", -1, "authorId", 1);
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> http.toBlocking().exchange(HttpRequest.POST("/api/books", invalid), BookView.class));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        ApiError error = e.getResponse().getBody(ApiError.class).orElseThrow();
        assertNotNull(error.fieldErrors());
        assertTrue(error.fieldErrors().containsKey("title"));
        assertTrue(error.fieldErrors().containsKey("isbn"));
        assertTrue(error.fieldErrors().containsKey("availableCopies"));
    }

    @Test
    void duplicateIsbnReturns409() {
        Long authorId = newAuthorId();
        BookRequest first = TestData.book("Original", authorId, 1);
        client.createBook(first);
        BookRequest copy = new BookRequest("Copy", first.isbn(), 2001, Genre.POETRY, 1, authorId);
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class, () -> client.createBook(copy));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void unknownAuthorReturns409() {
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> client.createBook(TestData.book("Orphan", 999_999L, 1)));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }
}
