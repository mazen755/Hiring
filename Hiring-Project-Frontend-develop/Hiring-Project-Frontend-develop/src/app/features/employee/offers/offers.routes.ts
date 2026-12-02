import { Routes } from '@angular/router';

export const EMPLOYEE_OFFERS_ROUTES: Routes = [
  {
    path: '',
    title: 'My Offers',
    loadComponent: () =>
      import('./pages/my-offers/my-offers').then((m) => m.MyOffers),
  },
  {
    path: ':id',
    title: 'Offer Details',
    loadComponent: () =>
      import('./pages/offer-details/offer-details').then((m) => m.OfferDetails),
  },
];
