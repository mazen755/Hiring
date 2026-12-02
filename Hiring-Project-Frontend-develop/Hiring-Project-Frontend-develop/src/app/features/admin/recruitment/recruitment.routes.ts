import { Routes } from '@angular/router';

export const ADMIN_RECRUITMENT_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'jobs' },
  {
    path: 'jobs',
    title: 'Jobs Overview',
    loadComponent: () =>
      import('./pages/jobs-overview/jobs-overview').then((m) => m.JobsOverview),
  },
  {
    path: 'processes',
    title: 'Processes Overview',
    loadComponent: () =>
      import('./pages/processes-overview/processes-overview').then((m) => m.ProcessesOverview),
  },
  {
    path: 'applications',
    title: 'Applications Overview',
    loadComponent: () =>
      import('./pages/applications-overview/applications-overview').then((m) => m.ApplicationsOverview),
  },
  {
    path: 'applications/:id',
    title: 'Application Details',
    loadComponent: () =>
      import('./pages/application-details/application-details').then((m) => m.ApplicationDetails),
  },
];
