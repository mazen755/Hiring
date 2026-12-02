import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    title: 'Dashboard',
    loadComponent: () =>
      import('./dashboard/pages/dashboard/dashboard').then((m) => m.Dashboard),
  },
  {
    path: 'users',
    loadChildren: () =>
      import('./users/users.routes').then((m) => m.ADMIN_USERS_ROUTES),
  },
  {
    path: 'recruitment',
    loadChildren: () =>
      import('./recruitment/recruitment.routes').then((m) => m.ADMIN_RECRUITMENT_ROUTES),
  },
  {
    path: 'audit-log',
    loadChildren: () =>
      import('./audit-log/audit-log.routes').then((m) => m.ADMIN_AUDIT_LOG_ROUTES),
  },
];
