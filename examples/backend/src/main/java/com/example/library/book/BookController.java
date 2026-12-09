package com.example.library.book;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Put;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.http.annotation.Status;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

/**
 * GET    /api/books?title=&genre=&authorId=&available=   list + filters
 * GET    /api/books/{id}                                  one book (404 if missing)
 * POST   /api/books                                       create (201 + Location)
 * PUT    /api/books/{id}                                  update
 * DELETE /api/books/{id}                                  delete (204)
 */
@Controller("/api/books")
@ExecuteOn(TaskExecutors.BLOCKING)
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @Get
    public List<BookView> list(@Nullable @QueryValue String title,
                               @Nullable @QueryValue Genre genre,
                               @Nullable @QueryValue Long authorId,
                               @Nullable @QueryValue Boolean available) {
        return service.search(title, genre, authorId, available);
    }

    @Get("/{id}")
    public BookView get(Long id) {
        return service.findById(id);
    }

    @Post
    public HttpResponse<BookView> create(@Body @Valid BookRequest request) {
        BookView created = service.create(request);
        return HttpResponse.created(created, URI.create("/api/books/" + created.id()));
    }

    @Put("/{id}")
    public BookView update(Long id, @Body @Valid BookRequest request) {
        return service.update(id, request);
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void delete(Long id) {
        service.delete(id);
    }
}
