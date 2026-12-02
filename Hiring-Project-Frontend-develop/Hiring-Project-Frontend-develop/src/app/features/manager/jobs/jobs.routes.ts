import { Routes } from '@angular/router';

export const MANAGER_JOBS_ROUTES: Routes = [
  {
    path: '',
    title: 'Jobs',
    loadComponent: () =>
      import('./pages/jobs-list/jobs-list').then((m) => m.JobsList),
  },
  {
    path: 'add',
    title: 'Add Job',
    loadComponent: () =>
      import('./pages/add-job/add-job').then((m) => m.AddJob),
  },
  {
    path: ':id',
    title: 'Job Details',
    loadComponent: () =>
      import('./pages/job-details/job-details').then((m) => m.JobDetails),
  },
  {
    path: ':id/edit',
    title: 'Edit Job',
    loadComponent: () =>
      import('./pages/edit-job/edit-job').then((m) => m.EditJob),
  },
];
