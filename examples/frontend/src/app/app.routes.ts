import { Routes } from '@angular/router';
import { Home } from './home/home';
import { BookList } from './books/book-list';

// Each URL shows one page component inside <router-outlet>.
export const routes: Routes = [
  { path: '', component: Home, title: 'Library' },
  { path: 'books', component: BookList, title: 'Books' },
  { path: '**', redirectTo: '' },
];
