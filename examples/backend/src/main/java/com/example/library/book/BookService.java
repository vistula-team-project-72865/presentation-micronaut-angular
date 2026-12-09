package com.example.library.book;

import com.example.library.author.AuthorRepository;
import com.example.library.common.ConflictException;
import com.example.library.common.NotFoundException;
import com.example.library.loan.LoanRepository;
import io.micronaut.core.annotation.Nullable;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
public class BookService {

    private final BookRepository books;
    private final AuthorRepository authors;
    private final LoanRepository loans;

    public BookService(BookRepository books, AuthorRepository authors, LoanRepository loans) {
        this.books = books;
        this.authors = authors;
        this.loans = loans;
    }

    public List<BookView> search(@Nullable String title, @Nullable Genre genre,
                                 @Nullable Long authorId, @Nullable Boolean available) {
        String t = (title == null || title.isBlank()) ? null : title.trim();
        return books.search(t, genre == null ? null : genre.name(), authorId, available);
    }

    public BookView findById(Long id) {
        return books.findViewById(id).orElseThrow(() -> new NotFoundException("Book", id));
    }

    public BookView create(BookRequest r) {
        checkAuthorExists(r.authorId());
        if (books.existsByIsbn(r.isbn())) {
            throw new ConflictException("A book with ISBN " + r.isbn() + " already exists");
        }
        Book saved = books.save(toEntity(null, r));
        return findById(saved.id());
    }

    public BookView update(Long id, BookRequest r) {
        if (!books.existsById(id)) {
            throw new NotFoundException("Book", id);
        }
        checkAuthorExists(r.authorId());
        if (books.existsByIsbnAndIdNotEqual(r.isbn(), id)) {
            throw new ConflictException("A book with ISBN " + r.isbn() + " already exists");
        }
        books.update(toEntity(id, r));
        return findById(id);
    }

    public void delete(Long id) {
        if (!books.existsById(id)) {
            throw new NotFoundException("Book", id);
        }
        if (loans.countByBookId(id) > 0) {
            throw new ConflictException("Book " + id + " has loan history and cannot be deleted");
        }
        books.deleteById(id);
    }

    private void checkAuthorExists(Long authorId) {
        if (!authors.existsById(authorId)) {
            // 404 would be confusing (the URL exists); the problem is in the body -> 409 with a message
            throw new ConflictException("Author " + authorId + " does not exist");
        }
    }

    private static Book toEntity(@Nullable Long id, BookRequest r) {
        return new Book(id, r.title().trim(), r.isbn(), r.publicationYear(), r.genre().name(),
                r.availableCopies(), r.authorId());
    }
}
