package com.example.library.author;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Put;
import io.micronaut.http.annotation.Status;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import com.example.library.book.BookView;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for authors.
 * {@code @ExecuteOn(BLOCKING)}: JDBC calls block, so they must not run on the Netty event loop.
 */
@Controller("/api/authors")
@ExecuteOn(TaskExecutors.BLOCKING)
public class AuthorController {

    private final AuthorService service;

    public AuthorController(AuthorService service) {
        this.service = service;
    }

    @Get
    public List<AuthorView> list() {
        return service.findAll();
    }

    @Get("/{id}")
    public AuthorView get(Long id) {
        return service.findById(id);
    }

    /** GET /api/authors/{id}/books – the author's books (relationship authors 1 ──< books) */
    @Get("/{id}/books")
    public List<BookView> books(Long id) {
        return service.findBooks(id);
    }

    @Post
    public HttpResponse<AuthorView> create(@Body @Valid AuthorRequest request) {
        AuthorView created = service.create(request);
        return HttpResponse.created(created, URI.create("/api/authors/" + created.id()));
    }

    @Put("/{id}")
    public AuthorView update(Long id, @Body @Valid AuthorRequest request) {
        return service.update(id, request);
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void delete(Long id) {
        service.delete(id);
    }
}
