import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { BookForm } from './book-form';

describe('BookForm', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [BookForm],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  async function createForm() {
    const fixture = TestBed.createComponent(BookForm);
    await fixture.whenStable();
    http.expectOne('http://localhost:8080/api/authors').flush([
      { id: 1, name: 'Bolesław Prus', country: 'Poland', birthYear: 1847, bookCount: 1 },
    ]);
    await fixture.whenStable();
    return fixture;
  }

  it('does not send the request when the form is invalid', async () => {
    const fixture = await createForm();
    const el = fixture.nativeElement as HTMLElement;

    el.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await fixture.whenStable();

    http.expectNone('http://localhost:8080/api/books');
    expect(el.textContent).toContain('Title is required.');
  });

  it('shows fieldErrors from a 400 response under the fields', async () => {
    const fixture = await createForm();
    // 'form' is protected – in a test we reach it through a cast to fill in valid values quickly
    (fixture.componentInstance as any).form.setValue({
      title: 'Lalka', isbn: '978-83-240-0001-2', publicationYear: 1890,
      genre: 'NOVEL', availableCopies: 2, authorId: 1,
    });

    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    http.expectOne('http://localhost:8080/api/books').flush(
      { status: 400, error: 'Bad Request', message: 'Validation failed', fieldErrors: { isbn: 'isbn already used' } },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Validation failed');
    expect(text).toContain('isbn already used');
  });
});
