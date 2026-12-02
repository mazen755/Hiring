import { UserRole } from '../enums/user-role.enum';

/** Where each role lands after login (and when a logged-in user opens /auth). */
export const ROLE_HOME: Record<UserRole, string> = {
  [UserRole.Admin]: '/admin/dashboard',
  [UserRole.Manager]: '/manager/dashboard',
  [UserRole.Employee]: '/employee/dashboard',
};
