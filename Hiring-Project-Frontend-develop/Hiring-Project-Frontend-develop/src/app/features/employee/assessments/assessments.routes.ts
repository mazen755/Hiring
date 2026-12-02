import { Routes } from '@angular/router';

export const EMPLOYEE_ASSESSMENTS_ROUTES: Routes = [
  {
    path: '',
    title: 'My Assessments',
    loadComponent: () =>
      import('./pages/assessments-list/assessments-list').then((m) => m.AssessmentsList),
  },
  {
    path: ':id',
    title: 'Complete Assessment',
    loadComponent: () =>
      import('./pages/complete-assessment/complete-assessment').then((m) => m.CompleteAssessment),
  },
];
