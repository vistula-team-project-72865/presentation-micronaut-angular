import { Routes } from '@angular/router';
import { Home } from './home/home';

// Each URL shows one page component inside <router-outlet>.
export const routes: Routes = [
  { path: '', component: Home, title: 'Library' },
  { path: '**', redirectTo: '' },
];
