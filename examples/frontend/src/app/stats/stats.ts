import { Component, computed, inject, signal } from '@angular/core';
import { LibraryApi } from '../core/library-api';
import { errorMessage } from '../core/api-errors';
import { GenreStats, genreLabel } from '../core/models';

/** /stats – statistics per genre, calculated by PostgreSQL (GET /api/stats/genres). */
@Component({
  selector: 'app-stats',
  templateUrl: './stats.html',
  styleUrl: './stats.css',
})
export class Stats {
  private readonly api = inject(LibraryApi);

  protected readonly genreLabel = genreLabel;
  protected readonly stats = signal<GenreStats[]>([]);
  protected readonly error = signal('');

  // computed: recalculated automatically whenever stats() changes
  protected readonly totalBooks = computed(() => this.stats().reduce((sum, s) => sum + s.bookCount, 0));
  protected readonly totalCopies = computed(() => this.stats().reduce((sum, s) => sum + s.availableCopies, 0));
  protected readonly maxBooks = computed(() => Math.max(1, ...this.stats().map((s) => s.bookCount)));

  constructor() {
    this.api.getGenreStats().subscribe({
      next: (stats) => this.stats.set(stats),
      error: (err) => this.error.set(errorMessage(err)),
    });
  }

  /** Width of the bar in percent, relative to the genre with the most books. */
  protected barWidth(s: GenreStats): number {
    return Math.round((s.bookCount / this.maxBooks()) * 100);
  }
}
