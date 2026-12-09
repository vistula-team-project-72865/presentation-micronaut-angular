import { Component, inject, signal } from '@angular/core';
import { LibraryApi } from '../core/library-api';
import { errorMessage } from '../core/api-errors';

/** Start page: shows whether the frontend can reach the backend (GET /api/info). */
@Component({
  selector: 'app-home',
  templateUrl: './home.html',
})
export class Home {
  private readonly api = inject(LibraryApi);

  // signals: when they change, Angular updates the template automatically
  protected readonly info = signal<Record<string, unknown> | null>(null);
  protected readonly error = signal('');

  constructor() {
    this.api.getInfo().subscribe({
      next: (info) => this.info.set(info),
      error: (err) => this.error.set(errorMessage(err)),
    });
  }
}
