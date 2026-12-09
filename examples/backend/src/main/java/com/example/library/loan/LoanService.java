package com.example.library.loan;

import com.example.library.book.BookRepository;
import com.example.library.common.ConflictException;
import com.example.library.common.NotFoundException;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.List;

/**
 * Borrowing and returning books. Each operation changes TWO tables, so it runs in ONE transaction:
 * if anything fails after the first UPDATE, PostgreSQL rolls everything back.
 */
@Singleton
public class LoanService {

    private final LoanRepository loans;
    private final BookRepository books;

    public LoanService(LoanRepository loans, BookRepository books) {
        this.loans = loans;
        this.books = books;
    }

    public List<LoanView> findActive() {
        return loans.findActiveViews();
    }

    @Transactional
    public LoanView borrow(Long bookId, String borrowerName) {
        if (!books.existsById(bookId)) {
            throw new NotFoundException("Book", bookId);
        }
        // 1) take one copy (atomic UPDATE ... WHERE available_copies > 0)
        if (books.decrementAvailableCopies(bookId) == 0) {
            throw new ConflictException("No copies of book " + bookId + " are available");
        }
        // 2) record who borrowed it. If this INSERT fails (e.g. CHECK constraint on borrower_name),
        //    the exception leaves the method and the UPDATE from step 1 is rolled back.
        Loan loan = loans.save(new Loan(null, bookId, borrowerName == null ? null : borrowerName.trim(),
                Instant.now(), null));
        return loans.findViewById(loan.id()).orElseThrow();
    }

    @Transactional
    public LoanView returnBook(Long loanId) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new NotFoundException("Loan", loanId));
        if (loans.markReturned(loanId) == 0) {
            throw new ConflictException("Loan " + loanId + " has already been returned");
        }
        books.incrementAvailableCopies(loan.bookId());
        return loans.findViewById(loanId).orElseThrow();
    }
}
