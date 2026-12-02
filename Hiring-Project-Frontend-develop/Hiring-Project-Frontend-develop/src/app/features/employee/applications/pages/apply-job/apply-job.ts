import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { employmentTypeLabel } from '@shared/utils/display.utils';
import { Job } from '../../../jobs/models/job.model';
import { EmployeeJobsService } from '../../../jobs/services/employee-jobs.service';
import { CreateApplicationRequest } from '../../models/application.model';
import { EmployeeApplicationsService } from '../../services/employee-applications.service';

@Component({
  selector: 'app-apply-job',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './apply-job.html',
  styleUrl: './apply-job.css',
})
export class ApplyJob {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly jobsService = inject(EmployeeJobsService);
  private readonly applicationsService = inject(EmployeeApplicationsService);

  readonly job = signal<Job | null>(null);
  readonly loading = signal(true);
  readonly submitting = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly alreadyApplied = signal(false);
  readonly employmentTypeLabel = employmentTypeLabel;

  readonly form = this.fb.nonNullable.group({
    skills: [''],
    referral: [''],
    linkedin: [''],
    github: [''],
  });

  private readonly processId: number;

  constructor() {
    this.processId = Number(this.route.snapshot.paramMap.get('jobId'));
    if (!Number.isFinite(this.processId) || this.processId <= 0) {
      this.loading.set(false);
      this.errorMessage.set('Invalid job reference.');
      return;
    }
    this.jobsService.getByProcessId(this.processId).subscribe({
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

  submit(): void {
    if (this.submitting()) return;

    this.submitting.set(true);
    this.errorMessage.set(null);
    this.alreadyApplied.set(false);

    this.applicationsService.create(this.buildRequest()).subscribe({
      next: (application) => {
        this.submitting.set(false);
        void this.router.navigate(['/employee/applications', application.id]);
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        if (error instanceof ApiError) {
          this.errorMessage.set(error.message);
          this.alreadyApplied.set(error.status === 409);
        } else {
          this.errorMessage.set('Could not submit your application. Please try again.');
        }
      },
    });
  }

  private buildRequest(): CreateApplicationRequest {
    const { skills, referral, linkedin, github } = this.form.getRawValue();
    const socialLinks: Record<string, string> = {};
    if (linkedin.trim()) socialLinks['linkedin'] = linkedin.trim();
    if (github.trim()) socialLinks['github'] = github.trim();

    const request: CreateApplicationRequest = { processId: this.processId };
    if (skills.trim()) request.skills = skills.trim();
    if (referral.trim()) request.referral = referral.trim();
    if (Object.keys(socialLinks).length > 0) request.socialLinks = socialLinks;
    return request;
  }
}
