import { Routes } from '@angular/router';

export const MANAGER_INTERVIEWS_ROUTES: Routes = [
  {
    path: '',
    title: 'Interviews',
    loadComponent: () =>
      import('./pages/interviews-list/interviews-list').then((m) => m.InterviewsList),
  },
];
