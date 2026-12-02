import { Routes } from '@angular/router';

export const MANAGER_OFFERS_ROUTES: Routes = [
  {
    path: '',
    title: 'Offers',
    loadComponent: () =>
      import('./pages/offers-list/offers-list').then((m) => m.OffersList),
  },
];
