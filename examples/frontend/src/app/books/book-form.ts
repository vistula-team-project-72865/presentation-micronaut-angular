import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LibraryApi } from '../core/library-api';
import { errorMessage, fieldErrors } from '../core/api-errors';
import { AuthorView, BookRequest, BookView, GENRES, Genre, genreLabel } from '../core/models';

/**
 * One form for both "new book" (/books/new) and "edit book" (/books/:id/edit).
 * Validation happens twice:
 *  1. in the browser (Validators) – instant feedback, same rules as the backend
 *  2. on the server – 400 fieldErrors are shown under the fields, 409 as a message at the top
 */
@Component({
  selector: 'app-book-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './book-form.html',
})
export class BookForm implements OnInit {
  private readonly api = inject(LibraryApi);
  private readonly router = inject(Router);

  /** Route parameter :id (only on the edit page). Filled thanks to withComponentInputBinding(). */
  readonly id = input<string>();

  protected readonly genres = GENRES;
  protected readonly genreLabel = genreLabel;
  protected readonly authors = signal<AuthorView[]>([]);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  /** Field errors sent by the backend in a 400 response, e.g. {isbn: "isbn must contain ..."} */
  protected readonly serverErrors = signal<Record<string, string>>({});

  // Same rules as BookRequest.java on the backend
  protected readonly form = inject(FormBuilder).group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    isbn: ['', [Validators.required, Validators.pattern(/^[0-9][0-9-]{8,15}[0-9Xx]$/)]],
    publicationYear: [null as number | null, [Validators.min(1000), Validators.max(2100)]],
    genre: ['' as Genre | '', Validators.required],
    availableCopies: [1 as number | null, [Validators.required, Validators.min(0)]],
    authorId: [null as number | null, Validators.required],
  });

  get isEdit(): boolean {
    return !!this.id();
  }

  ngOnInit(): void {
    this.api.getAuthors().subscribe({
      next: (authors) => this.authors.set(authors),
      error: (err) => this.error.set(errorMessage(err)),
    });

    if (this.isEdit) {
      this.api.getBook(Number(this.id())).subscribe({
        next: (book: BookView) => this.form.patchValue(book),
        error: (err) => this.error.set(errorMessage(err)), // 404 "Book 99 not found"
      });
    }
  }

  /** True when a field should be shown red: browser rule broken (after touching it) or server error. */
  protected invalid(field: string): boolean {
    const control = this.form.get(field);
    return (!!control && control.invalid && control.touched) || !!this.serverErrors()[field];
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched(); // show all browser-side errors
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.serverErrors.set({});

    const book = this.form.getRawValue() as BookRequest;
    const request = this.isEdit
      ? this.api.updateBook(Number(this.id()), book)
      : this.api.createBook(book);

    request.subscribe({
      // after saving, open the details page of the saved book
      next: (saved) => this.router.navigate(['/books', saved.id]),
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err)); // 400
        this.error.set(errorMessage(err)); // 400 "Validation failed", 409 "Book with ISBN ... already exists"
      },
    });
  }
}
