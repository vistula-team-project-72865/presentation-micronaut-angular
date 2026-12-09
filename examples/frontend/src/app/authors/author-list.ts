import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LibraryApi } from '../core/library-api';
import { errorMessage, fieldErrors } from '../core/api-errors';
import { AuthorRequest, AuthorView } from '../core/models';

/** /authors – list of authors with their number of books, a form to add one, and delete. */
@Component({
  selector: 'app-author-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './author-list.html',
})
export class AuthorList {
  private readonly api = inject(LibraryApi);

  protected readonly authors = signal<AuthorView[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected readonly serverErrors = signal<Record<string, string>>({});

  // Same rules as AuthorRequest.java
  protected readonly form = inject(FormBuilder).group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    country: ['', Validators.maxLength(80)],
    birthYear: [null as number | null, [Validators.min(1000), Validators.max(2100)]],
  });

  constructor() {
    this.load();
  }

  private load(): void {
    this.api.getAuthors().subscribe({
      next: (authors) => {
        this.authors.set(authors);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  protected add(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.error.set('');
    this.message.set('');
    this.serverErrors.set({});

    const value = this.form.getRawValue();
    const author: AuthorRequest = {
      name: value.name!.trim(),
      country: value.country?.trim() || null, // empty text -> null
      birthYear: value.birthYear ?? null,
    };
    this.api.createAuthor(author).subscribe({
      next: (created) => {
        this.message.set(`Author "${created.name}" was added.`);
        this.form.reset();
        this.load();
      },
      error: (err) => {
        this.serverErrors.set(fieldErrors(err));
        this.error.set(errorMessage(err));
      },
    });
  }

  protected remove(author: AuthorView): void {
    if (!confirm(`Delete author "${author.name}"?`)) {
      return;
    }
    this.error.set('');
    this.message.set('');
    this.api.deleteAuthor(author.id).subscribe({
      next: () => {
        this.message.set(`Author "${author.name}" was deleted.`);
        this.load();
      },
      // 409 when the author still has books
      error: (err) => this.error.set(errorMessage(err)),
    });
  }
}
