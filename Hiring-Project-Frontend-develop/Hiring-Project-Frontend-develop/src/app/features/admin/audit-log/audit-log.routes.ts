import { Routes } from '@angular/router';

export const ADMIN_AUDIT_LOG_ROUTES: Routes = [
  {
    path: '',
    title: 'Audit Log',
    loadComponent: () =>
      import('./pages/audit-log/audit-log').then((m) => m.AuditLog),
  },
];
