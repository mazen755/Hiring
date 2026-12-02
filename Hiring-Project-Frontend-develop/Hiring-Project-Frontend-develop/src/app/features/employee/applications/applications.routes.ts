import { Routes } from '@angular/router';

export const EMPLOYEE_APPLICATIONS_ROUTES: Routes = [
  {
    path: '',
    title: 'My Applications',
    loadComponent: () =>
      import('./pages/my-applications/my-applications').then((m) => m.MyApplications),
  },
  {
    path: 'apply/:jobId',
    title: 'Apply Job',
    loadComponent: () =>
      import('./pages/apply-job/apply-job').then((m) => m.ApplyJob),
  },
  {
    path: ':id',
    title: 'Application Tracking',
    loadComponent: () =>
      import('./pages/application-tracking/application-tracking').then((m) => m.ApplicationTracking),
  },
];
