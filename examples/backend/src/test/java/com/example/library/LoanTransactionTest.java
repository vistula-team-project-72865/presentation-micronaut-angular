package com.example.library;

import com.example.library.book.Book;
import com.example.library.book.BookRepository;
import com.example.library.common.ConflictException;
import com.example.library.loan.LoanService;
import com.example.library.loan.LoanView;
import io.micronaut.data.exceptions.DataAccessException;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import com.example.library.loan.BorrowRequest;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Transactions: borrowing changes books AND loans. transactional = false means the TEST itself
 * does not wrap each method in a transaction, so we see exactly what LoanService commits or rolls back.
 */
@MicronautTest(transactional = false)
class LoanTransactionTest {

    @Inject
    LoanService loans;

    @Inject
    BookRepository books;

    @Inject
    LibraryClient client;

    private Long bookWithCopies(int copies) {
        Long authorId = client.createAuthor(TestData.author("Loan Author " + System.nanoTime())).body().id();
        Book book = books.save(new Book(null, "Loan Book", TestData.uniqueIsbn(), 2000, "NOVEL", copies, authorId));
        return book.id();
    }

    private int copies(Long bookId) {
        return books.findById(bookId).orElseThrow().availableCopies();
    }

    @Test
    void borrowAndReturnUpdateBothTables() {
        Long bookId = bookWithCopies(1);

        LoanView loan = loans.borrow(bookId, "Alice");
        assertNotNull(loan.id());
        assertEquals(0, copies(bookId));

        // the last copy is gone -> 409
        assertThrows(ConflictException.class, () -> loans.borrow(bookId, "Bob"));
        assertEquals(0, copies(bookId));

        LoanView returned = loans.returnBook(loan.id());
        assertNotNull(returned.returnedAt());
        assertEquals(1, copies(bookId));

        // returning twice is a conflict
        assertThrows(ConflictException.class, () -> loans.returnBook(loan.id()));
        assertEquals(1, copies(bookId));
    }

    @Test
    void failedInsertRollsBackTheDecrement() {
        Long bookId = bookWithCopies(2);

        // "   " passes Java (the service is called directly, without @Valid) but violates
        // CHECK (length(trim(borrower_name)) > 0) in PostgreSQL -> INSERT fails after the UPDATE
        assertThrows(DataAccessException.class, () -> loans.borrow(bookId, "   "));

        // the UPDATE books SET available_copies = available_copies - 1 was rolled back
        assertEquals(2, copies(bookId));
    }

    @Test
    void borrowOverHttpReturns201And409WhenNoCopiesLeft() {
        Long bookId = bookWithCopies(1);
        assertEquals(HttpStatus.CREATED, client.borrow(bookId, new BorrowRequest("Carol")).getStatus());
        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
                () -> client.borrow(bookId, new BorrowRequest("Dave")));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }
}
