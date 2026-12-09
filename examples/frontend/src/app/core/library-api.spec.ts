import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibraryApi } from './library-api';

// HttpTestingController replaces the real backend: we check which request was sent
// and answer it with fake data.
describe('LibraryApi', () => {
  let api: LibraryApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(LibraryApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify()); // no unexpected requests

  it('sends only the filled-in filters as query parameters', () => {
    api.getBooks({ title: '  pan ', genre: 'HISTORICAL', authorId: null, available: true }).subscribe();

    const req = http.expectOne((r) => r.url === 'http://localhost:8080/api/books');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('title')).toBe('pan');
    expect(req.request.params.get('genre')).toBe('HISTORICAL');
    expect(req.request.params.get('available')).toBe('true');
    expect(req.request.params.has('authorId')).toBe(false);
    req.flush([]);
  });

  it('borrows a book with POST /api/books/{id}/loans', () => {
    let title = '';
    api.borrowBook(3, 'Anna').subscribe((loan) => (title = loan.bookTitle));

    const req = http.expectOne('http://localhost:8080/api/books/3/loans');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ borrowerName: 'Anna' });
    req.flush({ id: 1, bookId: 3, bookTitle: 'Lalka', borrowerName: 'Anna', borrowedAt: '2026-12-09T10:00:00Z', returnedAt: null });

    expect(title).toBe('Lalka');
  });

  it('returns a loan with PUT /api/loans/{id}/return', () => {
    api.returnLoan(7).subscribe();
    const req = http.expectOne('http://localhost:8080/api/loans/7/return');
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });
});
