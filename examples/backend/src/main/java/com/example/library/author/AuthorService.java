package com.example.library.author;

import com.example.library.book.BookRepository;
import com.example.library.book.BookView;
import com.example.library.common.ConflictException;
import com.example.library.common.NotFoundException;
import jakarta.inject.Singleton;

import java.util.List;

/** Business rules for authors. Controllers stay thin; repositories only talk to the database. */
@Singleton
public class AuthorService {

    private final AuthorRepository authors;
    private final BookRepository books;

    // Constructor injection: Micronaut passes the repository beans in (wiring generated at compile time)
    public AuthorService(AuthorRepository authors, BookRepository books) {
        this.authors = authors;
        this.books = books;
    }

    public List<AuthorView> findAll() {
        return authors.findAllViews();
    }

    public AuthorView findById(Long id) {
        return authors.findViewById(id).orElseThrow(() -> new NotFoundException("Author", id));
    }

    /** Books written by the author; 404 if the author does not exist (an empty list would hide a wrong id). */
    public List<BookView> findBooks(Long id) {
        if (!authors.existsById(id)) {
            throw new NotFoundException("Author", id);
        }
        return books.findViewsByAuthorId(id);
    }

    public AuthorView create(AuthorRequest r) {
        Author saved = authors.save(new Author(null, r.name().trim(), r.country(), r.birthYear()));
        return findById(saved.id());
    }

    public AuthorView update(Long id, AuthorRequest r) {
        if (!authors.existsById(id)) {
            throw new NotFoundException("Author", id);
        }
        authors.update(new Author(id, r.name().trim(), r.country(), r.birthYear()));
        return findById(id);
    }

    public void delete(Long id) {
        if (!authors.existsById(id)) {
            throw new NotFoundException("Author", id);
        }
        long count = books.countByAuthorId(id);
        if (count > 0) {
            // Same rule as ON DELETE RESTRICT in the database, but with a clear message for the user
            throw new ConflictException("Author " + id + " still has " + count + " book(s); delete them first");
        }
        authors.deleteById(id);
    }
}
