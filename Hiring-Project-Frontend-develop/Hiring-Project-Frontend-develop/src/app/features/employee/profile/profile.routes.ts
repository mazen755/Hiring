import { Routes } from '@angular/router';

export const EMPLOYEE_PROFILE_ROUTES: Routes = [
  {
    path: '',
    title: 'My Profile',
    loadComponent: () =>
      import('./pages/my-profile/my-profile').then((m) => m.MyProfile),
  },
];
