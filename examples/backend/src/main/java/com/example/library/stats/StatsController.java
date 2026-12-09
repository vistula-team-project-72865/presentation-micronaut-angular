package com.example.library.stats;

import com.example.library.book.BookRepository;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

import java.util.List;

/** GET /api/stats/genres – aggregated numbers calculated by PostgreSQL (GROUP BY). */
@Controller("/api/stats")
@ExecuteOn(TaskExecutors.BLOCKING)
public class StatsController {

    private final BookRepository books;

    public StatsController(BookRepository books) {
        this.books = books;
    }

    @Get("/genres")
    public List<GenreStats> genres() {
        return books.genreStats();
    }
}
