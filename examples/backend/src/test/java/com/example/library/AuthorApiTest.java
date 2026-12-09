package com.example.library;

import com.example.library.author.AuthorView;
import com.example.library.book.BookRequest;
import com.example.library.book.BookView;
import com.example.library.book.Genre;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MicronautTest(transactional = false)
class AuthorApiTest {

    @Inject
    LibraryClient client;

    @Inject
    @Client("/")
    HttpClient http;

    @Test
    void booksOfAuthorAreSortedByYear() {
        AuthorView author = client.createAuthor(TestData.author("Author With Books " + System.nanoTime())).body();
        client.createBook(new BookRequest("Later", TestData.uniqueIsbn(), 1950, Genre.NOVEL, 1, author.id()));
        client.createBook(new BookRequest("Earlier", TestData.uniqueIsbn(), 1920, Genre.NOVEL, 1, author.id()));

        List<BookView> books = client.booksOfAuthor(author.id());
        assertEquals(List.of("Earlier", "Later"), books.stream().map(BookView::title).toList());
        assertTrue(books.stream().allMatch(b -> b.authorId().equals(author.id())));
    }

    @Test
    void authorWithoutBooksHasEmptyList() {
        AuthorView author = client.createAuthor(TestData.author("No Books Yet " + System.nanoTime())).body();
        assertTrue(client.booksOfAuthor(author.id()).isEmpty());
    }

    @Test
    void booksOfUnknownAuthorReturns404() {
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> http.toBlocking().exchange("/api/authors/999999/books", BookView[].class));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void bookCountComesFromLeftJoinGroupBy() {
        AuthorView author = client.createAuthor(TestData.author("Counting Author " + System.nanoTime())).body();
        assertEquals(0, author.bookCount()); // LEFT JOIN keeps authors without books

        client.createBook(TestData.book("One", author.id(), 1));
        client.createBook(TestData.book("Two", author.id(), 1));

        AuthorView reloaded = client.authors().stream()
                .filter(a -> a.id().equals(author.id())).findFirst().orElseThrow();
        assertEquals(2, reloaded.bookCount());
    }

    @Test
    void authorWithBooksCannotBeDeleted() {
        AuthorView author = client.createAuthor(TestData.author("Busy Author " + System.nanoTime())).body();
        client.createBook(TestData.book("Keeps author alive", author.id(), 1));

        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> client.deleteAuthor(author.id()));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void authorWithoutBooksCanBeDeleted() {
        AuthorView author = client.createAuthor(TestData.author("Lonely Author " + System.nanoTime())).body();
        assertEquals(HttpStatus.NO_CONTENT, client.deleteAuthor(author.id()).getStatus());
    }

    @Test
    void blankNameReturns400() {
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> client.createAuthor(TestData.author(" ")));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }
}
