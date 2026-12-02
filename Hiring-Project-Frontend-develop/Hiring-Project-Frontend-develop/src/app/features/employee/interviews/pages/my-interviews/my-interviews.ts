import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { EmployeeInterviewsService, InterviewItem } from '../../services/employee-interviews.service';

@Component({
  selector: 'app-my-interviews',
  imports: [RouterLink, DatePipe],
  templateUrl: './my-interviews.html',
  styleUrl: './my-interviews.css',
})
export class MyInterviews {
  private readonly interviewsService = inject(EmployeeInterviewsService);

  readonly items = signal<InterviewItem[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);

  constructor() {
    this.interviewsService.listMine().subscribe({
      next: (items) => {
        this.items.set(items);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.errorMessage.set(
          error instanceof ApiError ? error.message : 'Could not load your interviews.',
        );
      },
    });
  }
}
