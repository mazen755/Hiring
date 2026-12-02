import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ROLE_HOME } from '../config/app.constants';

/** Keeps logged-in users out of login/register by sending them to their dashboard. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const role = auth.role();
  return role ? router.createUrlTree([ROLE_HOME[role]]) : true;
};
