import { Routes } from '@angular/router';

export const ERRORS_ROUTES: Routes = [
  {
    path: 'not-found',
    title: 'Page Not Found',
    loadComponent: () =>
      import('./not-found/not-found').then((m) => m.NotFound),
  },
  {
    path: 'forbidden',
    title: 'Access Denied',
    loadComponent: () =>
      import('./forbidden/forbidden').then((m) => m.Forbidden),
  },
];
