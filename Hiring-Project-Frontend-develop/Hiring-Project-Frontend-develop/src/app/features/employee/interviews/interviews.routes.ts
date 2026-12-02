import { Routes } from '@angular/router';

export const EMPLOYEE_INTERVIEWS_ROUTES: Routes = [
  {
    path: '',
    title: 'My Interviews',
    loadComponent: () =>
      import('./pages/my-interviews/my-interviews').then((m) => m.MyInterviews),
  },
];
