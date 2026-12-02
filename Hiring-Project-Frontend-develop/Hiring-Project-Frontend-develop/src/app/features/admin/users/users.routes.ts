import { Routes } from '@angular/router';

export const ADMIN_USERS_ROUTES: Routes = [
  {
    path: '',
    title: 'Users',
    loadComponent: () =>
      import('./pages/users-list/users-list').then((m) => m.UsersList),
  },
  {
    path: 'create',
    title: 'Create User',
    loadComponent: () =>
      import('./pages/create-user/create-user').then((m) => m.CreateUser),
  },
  {
    path: ':id',
    title: 'User Details',
    loadComponent: () =>
      import('./pages/user-details/user-details').then((m) => m.UserDetails),
  },
];
