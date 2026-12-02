import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { AuthService } from '@core/services/auth.service';
import { ApplicationStage } from '@core/enums/application-stage.enum';
import { stageBadgeClass } from '@shared/utils/display.utils';
import { ApplicationSummary } from '@features/employee/applications/models/application.model';
import { EmployeeApplicationsService } from '@features/employee/applications/services/employee-applications.service';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private readonly auth = inject(AuthService);
  private readonly applicationsService = inject(EmployeeApplicationsService);

  readonly user = this.auth.currentUser;
  readonly applications = signal<ApplicationSummary[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly stageBadgeClass = stageBadgeClass;

  readonly total = computed(() => this.applications().length);
  readonly active = computed(
    () =>
      this.applications().filter(
        (application) =>
          ![
            ApplicationStage.Hired,
            ApplicationStage.Rejected,
            ApplicationStage.Withdrawn,
          ].includes(application.currentStage as ApplicationStage),
      ).length,
  );
  readonly hired = computed(
    () =>
      this.applications().filter(
        (application) => application.currentStage === ApplicationStage.Hired,
      ).length,
  );
  readonly missingCv = computed(
    () => this.applications().filter((application) => !application.cvUploaded).length,
  );
  readonly recent = computed(() => this.applications().slice(0, 5));

  constructor() {
    this.applicationsService.list().subscribe({
      next: (applications) => {
        this.applications.set(applications);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.errorMessage.set(
          error instanceof ApiError ? error.message : 'Could not load your dashboard.',
        );
      },
    });
  }
}
