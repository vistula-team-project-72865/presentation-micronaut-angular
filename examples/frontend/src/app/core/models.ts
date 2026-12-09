// TypeScript types for the JSON sent and received by the Micronaut REST API.
// They match the "JSON shapes" section of the README one to one.

export type Genre = 'NOVEL' | 'HISTORICAL' | 'SCIENCE_FICTION' | 'ADVENTURE' | 'POETRY' | 'NON_FICTION';

/** All genres, used to build <select> options. */
export const GENRES: Genre[] = ['NOVEL', 'HISTORICAL', 'SCIENCE_FICTION', 'ADVENTURE', 'POETRY', 'NON_FICTION'];

/** 'SCIENCE_FICTION' -> 'Science fiction' */
export function genreLabel(genre: string): string {
  const text = genre.replace(/_/g, ' ').toLowerCase();
  return text.charAt(0).toUpperCase() + text.slice(1);
}

export interface BookView {
  id: number;
  title: string;
  isbn: string;
  publicationYear: number | null;
  genre: Genre;
  availableCopies: number;
  authorId: number;
  authorName: string;
}

export interface BookRequest {
  title: string;
  isbn: string;
  publicationYear: number | null;
  genre: Genre;
  availableCopies: number;
  authorId: number;
}

/** Optional filters of GET /api/books – empty values are not sent. */
export interface BookFilter {
  title?: string;
  genre?: Genre | '';
  authorId?: number | null;
  available?: boolean | null;
}

export interface AuthorView {
  id: number;
  name: string;
  country: string | null;
  birthYear: number | null;
  bookCount: number;
}

export interface AuthorRequest {
  name: string;
  country: string | null;
  birthYear: number | null;
}

export interface LoanView {
  id: number;
  bookId: number;
  bookTitle: string;
  borrowerName: string;
  borrowedAt: string; // ISO date-time, e.g. "2026-12-09T10:15:30Z"
  returnedAt: string | null;
}

export interface GenreStats {
  genre: Genre;
  bookCount: number;
  availableCopies: number;
  unavailableTitles: number;
}

/** Error body returned by the backend for 400, 404 and 409. */
export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
  timestamp: string;
  fieldErrors: Record<string, string> | null;
}
