import { Routes } from '@angular/router';
import { authGuard } from '@core/guards/auth.guard';
import { guestGuard } from '@core/guards/guest.guard';
import { roleGuard } from '@core/guards/role.guard';
import { UserRole } from '@core/enums/user-role.enum';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'auth/login' },

  // Public: login / register (logged-in users are sent to their dashboard)
  {
    path: 'auth',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./layouts/auth-layout/auth-layout').then((m) => m.AuthLayout),
    children: [
      {
        path: '',
        loadChildren: () =>
          import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
      },
    ],
  },

  // Admin area
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard],
    data: { roles: [UserRole.Admin] },
    loadComponent: () =>
      import('./layouts/admin-layout/admin-layout').then((m) => m.AdminLayout),
    children: [
      {
        path: '',
        loadChildren: () =>
          import('./features/admin/admin.routes').then((m) => m.ADMIN_ROUTES),
      },
    ],
  },

  // Manager area
  {
    path: 'manager',
    canActivate: [authGuard, roleGuard],
    data: { roles: [UserRole.Manager] },
    loadComponent: () =>
      import('./layouts/manager-layout/manager-layout').then((m) => m.ManagerLayout),
    children: [
      {
        path: '',
        loadChildren: () =>
          import('./features/manager/manager.routes').then((m) => m.MANAGER_ROUTES),
      },
    ],
  },

  // Employee (Applicant) area
  {
    path: 'employee',
    canActivate: [authGuard, roleGuard],
    data: { roles: [UserRole.Employee] },
    loadComponent: () =>
      import('./layouts/employee-layout/employee-layout').then((m) => m.EmployeeLayout),
    children: [
      {
        path: '',
        loadChildren: () =>
          import('./features/employee/employee.routes').then((m) => m.EMPLOYEE_ROUTES),
      },
    ],
  },

  // Error pages
  {
    path: 'errors',
    loadChildren: () =>
      import('./features/errors/errors.routes').then((m) => m.ERRORS_ROUTES),
  },

  { path: '**', redirectTo: 'errors/not-found' },
];