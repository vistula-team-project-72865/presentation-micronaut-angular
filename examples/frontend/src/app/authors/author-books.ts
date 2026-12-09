import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { LibraryApi } from '../core/library-api';
import { errorMessage } from '../core/api-errors';
import { AuthorView, BookView, genreLabel } from '../core/models';

/** /authors/:id/books – one author and their books (GET /api/authors/{id}/books, oldest first). */
@Component({
  selector: 'app-author-books',
  imports: [RouterLink],
  templateUrl: './author-books.html',
})
export class AuthorBooks implements OnInit {
  private readonly api = inject(LibraryApi);

  readonly id = input.required<string>();

  protected readonly genreLabel = genreLabel;
  protected readonly author = signal<AuthorView | null>(null);
  protected readonly books = signal<BookView[]>([]);
  protected readonly error = signal('');

  ngOnInit(): void {
    const id = Number(this.id());
    // forkJoin: run both requests in parallel and continue when both have finished
    forkJoin({ author: this.api.getAuthor(id), books: this.api.getAuthorBooks(id) }).subscribe({
      next: ({ author, books }) => {
        this.author.set(author);
        this.books.set(books);
      },
      error: (err) => this.error.set(errorMessage(err)), // 404 unknown author
    });
  }
}
