import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { stageBadgeClass } from '@shared/utils/display.utils';
import { ApplicationSummary } from '../../models/application.model';
import { EmployeeApplicationsService } from '../../services/employee-applications.service';

@Component({
  selector: 'app-my-applications',
  imports: [RouterLink, DatePipe],
  templateUrl: './my-applications.html',
  styleUrl: './my-applications.css',
})
export class MyApplications {
  private readonly applicationsService = inject(EmployeeApplicationsService);

  readonly applications = signal<ApplicationSummary[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly stageBadgeClass = stageBadgeClass;

  constructor() {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.applicationsService.list().subscribe({
      next: (applications) => {
        this.applications.set(applications);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.errorMessage.set(
          error instanceof ApiError ? error.message : 'Could not load your applications.',
        );
      },
    });
  }
}
