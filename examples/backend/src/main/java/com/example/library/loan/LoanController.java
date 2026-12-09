package com.example.library.loan;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Put;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

/**
 * GET  /api/loans                  active loans
 * POST /api/books/{bookId}/loans   borrow a copy (201, or 409 if none left)
 * PUT  /api/loans/{id}/return      return it (200, or 409 if already returned)
 */
@Controller("/api")
@ExecuteOn(TaskExecutors.BLOCKING)
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @Get("/loans")
    public List<LoanView> active() {
        return service.findActive();
    }

    @Post("/books/{bookId}/loans")
    public HttpResponse<LoanView> borrow(Long bookId, @Body @Valid BorrowRequest request) {
        LoanView loan = service.borrow(bookId, request.borrowerName());
        return HttpResponse.created(loan, URI.create("/api/loans/" + loan.id()));
    }

    @Put("/loans/{id}/return")
    public LoanView giveBack(Long id) {
        return service.returnBook(id);
    }
}
