import { Routes } from '@angular/router';

export const MANAGER_HIRING_PROCESSES_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: '/manager/jobs' },
  {
    path: 'configure/:jobId',
    title: 'Configure Process',
    loadComponent: () =>
      import('./pages/configure-process/configure-process').then((m) => m.ConfigureProcess),
  },
  {
    path: ':id',
    title: 'Process Details',
    loadComponent: () =>
      import('./pages/process-details/process-details').then((m) => m.ProcessDetails),
  },
];
