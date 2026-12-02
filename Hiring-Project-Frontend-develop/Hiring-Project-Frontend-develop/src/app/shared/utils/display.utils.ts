import { EmploymentType } from '@core/enums/employment-type.enum';

export function humanize(value: string | null | undefined): string {
  if (!value) return '—';
  return value
    .split('_')
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
    .join(' ');
}

export function employmentTypeLabel(type: EmploymentType | string | null | undefined): string {
  return humanize(type);
}

export function stageBadgeClass(stage: string | null | undefined): string {
  switch (stage) {
    case 'APPLIED':
      return 'badge badge-applied';
    case 'SCREENING':
      return 'badge badge-screening';
    case 'ASSESSMENT':
      return 'badge badge-assessment';
    case 'INTERVIEW':
      return 'badge badge-interview';
    case 'OFFER':
      return 'badge badge-offer';
    case 'HIRED':
      return 'badge badge-hired';
    case 'REJECTED':
      return 'badge badge-rejected';
    case 'WITHDRAWN':
      return 'badge badge-withdrawn';
    default:
      return 'badge badge-neutral';
  }
}
