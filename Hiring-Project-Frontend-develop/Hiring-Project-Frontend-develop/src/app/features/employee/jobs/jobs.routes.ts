import { Routes } from '@angular/router';

export const EMPLOYEE_JOBS_ROUTES: Routes = [
  {
    path: '',
    title: 'Browse Jobs',
    loadComponent: () =>
      import('./pages/jobs-list/jobs-list').then((m) => m.JobsList),
  },
  {
    path: ':id',
    title: 'Job Details',
    loadComponent: () =>
      import('./pages/job-details/job-details').then((m) => m.JobDetails),
  },
];
