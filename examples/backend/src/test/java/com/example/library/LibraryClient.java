package com.example.library;

import com.example.library.author.AuthorRequest;
import com.example.library.author.AuthorView;
import com.example.library.book.BookRequest;
import com.example.library.book.BookView;
import com.example.library.book.Genre;
import com.example.library.loan.BorrowRequest;
import com.example.library.loan.LoanView;
import com.example.library.stats.GenreStats;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Put;
import io.micronaut.http.client.annotation.Client;

import java.util.List;
import java.util.Map;

/**
 * Declarative HTTP client: Micronaut generates the implementation at compile time.
 * Calling a method sends a real HTTP request to the embedded test server.
 * 4xx/5xx responses are thrown as HttpClientResponseException.
 */
@Client("/")
public interface LibraryClient {

    @Get("/api/books{?title,genre,authorId,available}")
    List<BookView> searchBooks(@Nullable String title, @Nullable Genre genre,
                               @Nullable Long authorId, @Nullable Boolean available);

    @Get("/api/books/{id}")
    BookView getBook(Long id);

    @Post("/api/books")
    HttpResponse<BookView> createBook(@Body BookRequest request);

    @Put("/api/books/{id}")
    BookView updateBook(Long id, @Body BookRequest request);

    @Delete("/api/books/{id}")
    HttpResponse<Void> deleteBook(Long id);

    @Get("/api/authors")
    List<AuthorView> authors();

    @Get("/api/authors/{id}/books")
    List<BookView> booksOfAuthor(Long id);

    @Post("/api/authors")
    HttpResponse<AuthorView> createAuthor(@Body AuthorRequest request);

    @Delete("/api/authors/{id}")
    HttpResponse<Void> deleteAuthor(Long id);

    @Post("/api/books/{bookId}/loans")
    HttpResponse<LoanView> borrow(Long bookId, @Body BorrowRequest request);

    @Put("/api/loans/{id}/return")
    LoanView giveBack(Long id);

    @Get("/api/stats/genres")
    List<GenreStats> genreStats();

    @Get("/api/info")
    Map<String, Object> info();
}
