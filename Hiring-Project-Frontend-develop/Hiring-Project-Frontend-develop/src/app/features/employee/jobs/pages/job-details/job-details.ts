import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { employmentTypeLabel } from '@shared/utils/display.utils';
import { Job } from '../../models/job.model';
import { EmployeeJobsService } from '../../services/employee-jobs.service';

@Component({
  selector: 'app-job-details',
  imports: [RouterLink, DatePipe],
  templateUrl: './job-details.html',
  styleUrl: './job-details.css',
})
export class JobDetails {
  private readonly route = inject(ActivatedRoute);
  private readonly jobsService = inject(EmployeeJobsService);

  readonly job = signal<Job | null>(null);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly employmentTypeLabel = employmentTypeLabel;

  constructor() {
    const processId = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(processId) || processId <= 0) {
      this.loading.set(false);
      this.errorMessage.set('Invalid job reference.');
      return;
    }

    this.jobsService.getByProcessId(processId).subscribe({
      next: (job) => {
        this.job.set(job);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.errorMessage.set(
          error instanceof ApiError ? error.message : 'Could not load this job.',
        );
      },
    });
  }
}
