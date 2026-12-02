import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { AssessmentItem, EmployeeAssessmentsService } from '../../services/employee-assessments.service';

@Component({
  selector: 'app-assessments-list',
  imports: [RouterLink, DatePipe],
  templateUrl: './assessments-list.html',
  styleUrl: './assessments-list.css',
})
export class AssessmentsList {
  private readonly assessmentsService = inject(EmployeeAssessmentsService);

  readonly items = signal<AssessmentItem[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);

  constructor() {
    this.assessmentsService.listMine().subscribe({
      next: (items) => {
        this.items.set(items);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.errorMessage.set(
          error instanceof ApiError ? error.message : 'Could not load your assessments.',
        );
      },
    });
  }
}
