import { Routes } from '@angular/router';

export const MANAGER_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    title: 'Dashboard',
    loadComponent: () =>
      import('./dashboard/pages/dashboard/dashboard').then((m) => m.Dashboard),
  },
  {
    path: 'jobs',
    loadChildren: () =>
      import('./jobs/jobs.routes').then((m) => m.MANAGER_JOBS_ROUTES),
  },
  {
    path: 'hiring-processes',
    loadChildren: () =>
      import('./hiring-processes/hiring-processes.routes').then((m) => m.MANAGER_HIRING_PROCESSES_ROUTES),
  },
  {
    path: 'applications',
    loadChildren: () =>
      import('./applications/applications.routes').then((m) => m.MANAGER_APPLICATIONS_ROUTES),
  },
  {
    path: 'interviews',
    loadChildren: () =>
      import('./interviews/interviews.routes').then((m) => m.MANAGER_INTERVIEWS_ROUTES),
  },
  {
    path: 'offers',
    loadChildren: () =>
      import('./offers/offers.routes').then((m) => m.MANAGER_OFFERS_ROUTES),
  },
];
