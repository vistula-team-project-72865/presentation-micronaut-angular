import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { LibraryApi } from '../core/library-api';
import { errorMessage } from '../core/api-errors';
import { LoanView } from '../core/models';

/** /loans – active loans (not returned yet) with a Return button. */
@Component({
  selector: 'app-loan-list',
  imports: [DatePipe, RouterLink],
  templateUrl: './loan-list.html',
})
export class LoanList {
  private readonly api = inject(LibraryApi);

  protected readonly loans = signal<LoanView[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly message = signal('');
  /** id of the loan whose Return button was just clicked (to disable it) */
  protected readonly returningId = signal<number | null>(null);

  constructor() {
    this.load();
  }

  private load(): void {
    this.api.getActiveLoans().subscribe({
      next: (loans) => {
        this.loans.set(loans);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  protected returnLoan(loan: LoanView): void {
    this.returningId.set(loan.id);
    this.error.set('');
    this.message.set('');
    this.api.returnLoan(loan.id).subscribe({
      next: () => {
        this.returningId.set(null);
        this.message.set(`"${loan.bookTitle}" was returned by ${loan.borrowerName}.`);
        this.load(); // the returned loan disappears from the active list
      },
      error: (err) => {
        this.returningId.set(null);
        this.error.set(errorMessage(err)); // 409 already returned
        this.load();
      },
    });
  }
}
