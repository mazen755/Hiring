import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { EmploymentType } from '@core/enums/employment-type.enum';
import { ApiError } from '@core/models/api-error.model';
import { Page } from '@core/models/pagination.model';
import { employmentTypeLabel } from '@shared/utils/display.utils';
import { Job } from '../../models/job.model';
import { EmployeeJobsService } from '../../services/employee-jobs.service';

@Component({
  selector: 'app-jobs-list',
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './jobs-list.html',
  styleUrl: './jobs-list.css',
})
export class JobsList {
  private readonly jobsService = inject(EmployeeJobsService);
  private readonly fb = inject(FormBuilder);

  readonly pageSize = 10;
  readonly employmentTypes = Object.values(EmploymentType);
  readonly employmentTypeLabel = employmentTypeLabel;

  readonly filterForm = this.fb.nonNullable.group({
    q: [''],
    location: [''],
    employmentType: [''],
  });

  readonly jobs = signal<Job[]>([]);
  readonly page = signal<Page<Job> | null>(null);
  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);

  constructor() {
    this.load(0);
  }

  search(): void {
    this.load(0);
  }

  clearFilters(): void {
    this.filterForm.reset({ q: '', location: '', employmentType: '' });
    this.load(0);
  }

  goToPage(pageIndex: number): void {
    const page = this.page();
    if (!page || pageIndex < 0 || pageIndex >= page.totalPages) return;
    this.load(pageIndex);
  }

  private load(pageIndex: number): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    const { q, location, employmentType } = this.filterForm.getRawValue();
    this.jobsService
      .search({
        q: q || undefined,
        location: location || undefined,
        employmentType: (employmentType as EmploymentType) || undefined,
        page: pageIndex,
        size: this.pageSize,
      })
      .subscribe({
        next: (response) => {
          this.page.set(response);
          this.jobs.set(response.content);
          this.loading.set(false);
        },
        error: (error: unknown) => {
          this.loading.set(false);
          this.jobs.set([]);
          this.page.set(null);
          this.errorMessage.set(
            error instanceof ApiError ? error.message : 'Could not load jobs. Please try again.',
          );
        },
      });
  }
}
