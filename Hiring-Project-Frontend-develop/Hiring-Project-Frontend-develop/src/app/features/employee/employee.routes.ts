import { Routes } from '@angular/router';

export const EMPLOYEE_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    title: 'Dashboard',
    loadComponent: () =>
      import('./dashboard/pages/dashboard/dashboard').then((m) => m.Dashboard),
  },
  {
    path: 'profile',
    loadChildren: () =>
      import('./profile/profile.routes').then((m) => m.EMPLOYEE_PROFILE_ROUTES),
  },
  {
    path: 'jobs',
    loadChildren: () =>
      import('./jobs/jobs.routes').then((m) => m.EMPLOYEE_JOBS_ROUTES),
  },
  {
    path: 'applications',
    loadChildren: () =>
      import('./applications/applications.routes').then((m) => m.EMPLOYEE_APPLICATIONS_ROUTES),
  },
  {
    path: 'assessments',
    loadChildren: () =>
      import('./assessments/assessments.routes').then((m) => m.EMPLOYEE_ASSESSMENTS_ROUTES),
  },
  {
    path: 'interviews',
    loadChildren: () =>
      import('./interviews/interviews.routes').then((m) => m.EMPLOYEE_INTERVIEWS_ROUTES),
  },
  {
    path: 'offers',
    loadChildren: () =>
      import('./offers/offers.routes').then((m) => m.EMPLOYEE_OFFERS_ROUTES),
  },
];
