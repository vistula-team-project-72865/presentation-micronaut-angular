import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LibraryApi } from '../core/library-api';
import { errorMessage, fieldErrors } from '../core/api-errors';
import { BookView, genreLabel } from '../core/models';

/**
 * /books/:id – details of one book and a form to borrow a copy.
 * Borrowing is a transaction on the backend: availableCopies - 1 and a new loan row.
 * When no copies are left the backend answers 409 "No copies ..." and we show that message.
 */
@Component({
  selector: 'app-book-details',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './book-details.html',
})
export class BookDetails implements OnInit {
  private readonly api = inject(LibraryApi);

  readonly id = input.required<string>();

  protected readonly genreLabel = genreLabel;
  protected readonly book = signal<BookView | null>(null);
  protected readonly error = signal('');
  protected readonly borrowError = signal('');
  protected readonly borrowSuccess = signal('');
  protected readonly borrowing = signal(false);

  protected readonly borrowForm = inject(FormBuilder).nonNullable.group({
    borrowerName: ['', [Validators.required, Validators.maxLength(100)]],
  });

  ngOnInit(): void {
    this.loadBook();
  }

  private loadBook(): void {
    this.api.getBook(Number(this.id())).subscribe({
      next: (book) => this.book.set(book),
      error: (err) => this.error.set(errorMessage(err)), // 404
    });
  }

  protected borrow(): void {
    const book = this.book();
    if (!book) return;
    if (this.borrowForm.invalid) {
      this.borrowForm.markAllAsTouched();
      return;
    }
    this.borrowing.set(true);
    this.borrowError.set('');
    this.borrowSuccess.set('');

    const name = this.borrowForm.getRawValue().borrowerName.trim();
    this.api.borrowBook(book.id, name).subscribe({
      next: (loan) => {
        this.borrowing.set(false);
        this.borrowSuccess.set(`"${loan.bookTitle}" was borrowed by ${loan.borrowerName}.`);
        this.borrowForm.reset();
        this.loadBook(); // availableCopies changed on the server
      },
      error: (err) => {
        this.borrowing.set(false);
        // 409 "No copies of ... are available" or 400 "borrowerName is required"
        this.borrowError.set(fieldErrors(err)['borrowerName'] ?? errorMessage(err));
      },
    });
  }
}
