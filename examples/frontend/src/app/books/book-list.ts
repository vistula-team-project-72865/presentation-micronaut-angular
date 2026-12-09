import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { debounceTime, startWith, switchMap, tap } from 'rxjs';
import { LibraryApi } from '../core/library-api';
import { errorMessage } from '../core/api-errors';
import { AuthorView, BookFilter, BookView, GENRES, genreLabel } from '../core/models';

/**
 * Books page: table of books + filters (title, genre, author, availability) + delete.
 * The filters are combinable – the backend receives all of them as query parameters.
 */
@Component({
  selector: 'app-book-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './book-list.html',
  styleUrl: './book-list.css',
})
export class BookList {
  private readonly api = inject(LibraryApi);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly genres = GENRES;
  protected readonly genreLabel = genreLabel;

  protected readonly books = signal<BookView[]>([]);
  protected readonly authors = signal<AuthorView[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly message = signal('');

  // 'available' is a string because a <select> gives strings: '' = all, 'true', 'false'
  protected readonly filters = inject(FormBuilder).nonNullable.group({
    title: '',
    genre: '',
    authorId: '',
    available: '',
  });

  constructor() {
    // authors for the "Author" filter
    this.api.getAuthors().subscribe({
      next: (authors) => this.authors.set(authors),
      error: (err) => this.error.set(errorMessage(err)),
    });

    // Every change of a filter loads the books again.
    // debounceTime: wait until the user stops typing; switchMap: cancel the previous request.
    this.filters.valueChanges
      .pipe(
        startWith(this.filters.getRawValue()),
        debounceTime(300),
        tap(() => this.loading.set(true)),
        switchMap(() => this.api.getBooks(this.currentFilter())),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (books) => {
          this.books.set(books);
          this.error.set('');
          this.loading.set(false);
        },
        error: (err) => {
          this.error.set(errorMessage(err));
          this.loading.set(false);
        },
      });
  }

  /** Converts the form values (strings) into the filter object expected by LibraryApi. */
  private currentFilter(): BookFilter {
    const f = this.filters.getRawValue();
    return {
      title: f.title,
      genre: f.genre as BookFilter['genre'],
      authorId: f.authorId ? Number(f.authorId) : null,
      available: f.available === '' ? null : f.available === 'true',
    };
  }

  protected reload(): void {
    this.api.getBooks(this.currentFilter()).subscribe({
      next: (books) => this.books.set(books),
      error: (err) => this.error.set(errorMessage(err)),
    });
  }

  protected clearFilters(): void {
    this.filters.reset();
  }

  protected deleteBook(book: BookView): void {
    if (!confirm(`Delete "${book.title}"?`)) {
      return;
    }
    this.message.set('');
    this.error.set('');
    this.api.deleteBook(book.id).subscribe({
      next: () => {
        this.message.set(`"${book.title}" was deleted.`);
        this.reload();
      },
      // 409 when the book has loans – the backend explains why
      error: (err) => this.error.set(errorMessage(err)),
    });
  }
}
