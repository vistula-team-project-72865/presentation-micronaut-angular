import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Stats } from './stats';

describe('Stats', () => {
  it('shows one row per genre and the totals', async () => {
    TestBed.configureTestingModule({
      imports: [Stats],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(Stats);

    http.expectOne('http://localhost:8080/api/stats/genres').flush([
      { genre: 'NOVEL', bookCount: 3, availableCopies: 5, unavailableTitles: 1 },
      { genre: 'POETRY', bookCount: 1, availableCopies: 2, unavailableTitles: 0 },
    ]);
    await fixture.whenStable();

    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelectorAll('tbody tr').length).toBe(2);
    expect(el.querySelector('.totals')?.textContent).toContain('4'); // 3 + 1 titles
    expect(el.textContent).toContain('Poetry');
  });
});
