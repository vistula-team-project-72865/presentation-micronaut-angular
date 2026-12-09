import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AuthorRequest, AuthorView, BookFilter, BookRequest, BookView, GenreStats, LoanView,
} from './models';

/**
 * The only class that talks to the backend. Every method is one REST endpoint from the README.
 * Components call these methods and subscribe to the returned Observable.
 */
@Injectable({ providedIn: 'root' })
export class LibraryApi {
  private readonly http = inject(HttpClient);
  private readonly url = environment.apiUrl + '/api';

  // ---------- books ----------

  getBooks(filter: BookFilter = {}): Observable<BookView[]> {
    // Only filled-in filters become query parameters: ?title=pan&genre=HISTORICAL
    let params = new HttpParams();
    if (filter.title?.trim()) params = params.set('title', filter.title.trim());
    if (filter.genre) params = params.set('genre', filter.genre);
    if (filter.authorId != null) params = params.set('authorId', filter.authorId);
    if (filter.available != null) params = params.set('available', filter.available);
    return this.http.get<BookView[]>(`${this.url}/books`, { params });
  }

  getBook(id: number): Observable<BookView> {
    return this.http.get<BookView>(`${this.url}/books/${id}`);
  }

  createBook(book: BookRequest): Observable<BookView> {
    return this.http.post<BookView>(`${this.url}/books`, book);
  }

  updateBook(id: number, book: BookRequest): Observable<BookView> {
    return this.http.put<BookView>(`${this.url}/books/${id}`, book);
  }

  deleteBook(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/books/${id}`);
  }

  // ---------- authors ----------

  getAuthors(): Observable<AuthorView[]> {
    return this.http.get<AuthorView[]>(`${this.url}/authors`);
  }

  getAuthor(id: number): Observable<AuthorView> {
    return this.http.get<AuthorView>(`${this.url}/authors/${id}`);
  }

  createAuthor(author: AuthorRequest): Observable<AuthorView> {
    return this.http.post<AuthorView>(`${this.url}/authors`, author);
  }

  deleteAuthor(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/authors/${id}`);
  }

  getAuthorBooks(id: number): Observable<BookView[]> {
    return this.http.get<BookView[]>(`${this.url}/authors/${id}/books`);
  }

  // ---------- loans ----------

  getActiveLoans(): Observable<LoanView[]> {
    return this.http.get<LoanView[]>(`${this.url}/loans`);
  }

  borrowBook(bookId: number, borrowerName: string): Observable<LoanView> {
    return this.http.post<LoanView>(`${this.url}/books/${bookId}/loans`, { borrowerName });
  }

  returnLoan(loanId: number): Observable<LoanView> {
    return this.http.put<LoanView>(`${this.url}/loans/${loanId}/return`, null);
  }

  // ---------- statistics and info ----------

  getGenreStats(): Observable<GenreStats[]> {
    return this.http.get<GenreStats[]>(`${this.url}/stats/genres`);
  }

  getInfo(): Observable<Record<string, unknown>> {
    return this.http.get<Record<string, unknown>>(`${this.url}/info`);
  }
}
