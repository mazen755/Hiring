import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { UserRole } from '../enums/user-role.enum';

/**
 * Allows the route only for roles listed in `data: { roles: [...] }`.
 * Others are sent to /errors/forbidden.
 */
export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const allowed = route.data['roles'] as UserRole[] | undefined;
  const role = auth.role();

  if (!allowed?.length) return true;
  if (role && allowed.includes(role)) return true;

  return router.createUrlTree(['/errors/forbidden']);
};
