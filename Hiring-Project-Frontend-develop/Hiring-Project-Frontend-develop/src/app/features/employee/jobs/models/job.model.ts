import { EmploymentType } from '@core/enums/employment-type.enum';

export interface Job {
  processId: number;
  jobId: number;
  title: string;
  description: string;
  employmentType: EmploymentType;
  requirements: string | null;
  location: string | null;
  createdAt: string;
}

export interface JobQuery {
  q?: string;
  location?: string;
  employmentType?: EmploymentType;
  page: number;
  size: number;
}
