import { Routes } from '@angular/router';

export const MANAGER_APPLICATIONS_ROUTES: Routes = [
  {
    path: '',
    title: 'Applications',
    loadComponent: () =>
      import('./pages/applications-list/applications-list').then((m) => m.ApplicationsList),
  },
  {
    path: ':id',
    title: 'Application Review',
    loadComponent: () =>
      import('./pages/application-review/application-review').then((m) => m.ApplicationReview),
  },
];
