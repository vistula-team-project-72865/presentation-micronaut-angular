import { Routes } from '@angular/router';
import { Home } from './home/home';
import { BookList } from './books/book-list';
import { BookForm } from './books/book-form';
import { BookDetails } from './books/book-details';
import { AuthorList } from './authors/author-list';
import { AuthorBooks } from './authors/author-books';
import { LoanList } from './loans/loan-list';
import { Stats } from './stats/stats';

// Each URL shows one page component inside <router-outlet>.
export const routes: Routes = [
  { path: '', component: Home, title: 'Library' },
  { path: 'books', component: BookList, title: 'Books' },
  { path: 'books/new', component: BookForm, title: 'New book' },
  { path: 'books/:id', component: BookDetails, title: 'Book details' },
  { path: 'books/:id/edit', component: BookForm, title: 'Edit book' },
  { path: 'authors', component: AuthorList, title: 'Authors' },
  { path: 'authors/:id/books', component: AuthorBooks, title: 'Author books' },
  { path: 'loans', component: LoanList, title: 'Active loans' },
  { path: 'stats', component: Stats, title: 'Statistics' },
  { path: '**', redirectTo: '' },
];
