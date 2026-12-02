import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiError } from '@core/models/api-error.model';
import { stageBadgeClass } from '@shared/utils/display.utils';
import {
  ApplicationDetail,
  AssessmentView,
  InterviewView,
} from '../../models/application.model';
import { EmployeeApplicationsService } from '../../services/employee-applications.service';

@Component({
  selector: 'app-application-tracking',
  imports: [RouterLink, DatePipe],
  templateUrl: './application-tracking.html',
  styleUrl: './application-tracking.css',
})
export class ApplicationTracking {
  private readonly route = inject(ActivatedRoute);
  private readonly applicationsService = inject(EmployeeApplicationsService);

  readonly application = signal<ApplicationDetail | null>(null);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly actionError = signal<string | null>(null);
  readonly actionMessage = signal<string | null>(null);

  readonly selectedCv = signal<File | null>(null);
  readonly uploading = signal(false);
  readonly completingAssessmentId = signal<number | null>(null);
  readonly attendingInterviewId = signal<number | null>(null);
  readonly drafts = signal<Record<number, string>>({});

  readonly stageBadgeClass = stageBadgeClass;

  private readonly applicationId: number;

  constructor() {
    this.applicationId = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(this.applicationId) || this.applicationId <= 0) {
      this.loading.set(false);
      this.errorMessage.set('Invalid application reference.');
      return;
    }
    this.load();
  }

  onCvSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedCv.set(input.files?.[0] ?? null);
    this.actionError.set(null);
  }

  uploadCv(): void {
    const file = this.selectedCv();
    if (!file || this.uploading()) return;

    this.uploading.set(true);
    this.actionError.set(null);
    this.actionMessage.set(null);

    this.applicationsService.uploadCv(this.applicationId, file).subscribe({
      next: () => {
        this.uploading.set(false);
        this.selectedCv.set(null);
        this.actionMessage.set('CV uploaded successfully.');
        this.load();
      },
      error: (error: unknown) => {
        this.uploading.set(false);
        this.actionError.set(this.messageOf(error, 'Could not upload the CV.'));
      },
    });
  }

  downloadCv(): void {
    this.actionError.set(null);
    this.applicationsService.downloadCv(this.applicationId).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `cv-application-${this.applicationId}`;
        link.click();
        URL.revokeObjectURL(url);
      },
      error: (error: unknown) => this.actionError.set(this.messageOf(error, 'Could not download the CV.')),
    });
  }

  setDraft(assessmentId: number, event: Event): void {
    const value = (event.target as HTMLTextAreaElement).value;
    this.drafts.update((drafts) => ({ ...drafts, [assessmentId]: value }));
  }

  draftFor(assessmentId: number): string {
    return this.drafts()[assessmentId] ?? '';
  }

  completeAssessment(assessment: AssessmentView): void {
    const submission = this.draftFor(assessment.id).trim();
    if (!submission || this.completingAssessmentId() !== null) return;

    this.completingAssessmentId.set(assessment.id);
    this.actionError.set(null);
    this.actionMessage.set(null);

    this.applicationsService
      .completeAssessment(this.applicationId, assessment.id, submission)
      .subscribe({
        next: (application) => {
          this.completingAssessmentId.set(null);
          this.application.set(application);
          this.drafts.update((drafts) => {
            const next = { ...drafts };
            delete next[assessment.id];
            return next;
          });
          this.actionMessage.set('Assessment submitted successfully.');
        },
        error: (error: unknown) => {
          this.completingAssessmentId.set(null);
          this.actionError.set(this.messageOf(error, 'Could not submit the assessment.'));
        },
      });
  }

  attendInterview(interview: InterviewView): void {
    if (this.attendingInterviewId() !== null) return;

    this.attendingInterviewId.set(interview.id);
    this.actionError.set(null);
    this.actionMessage.set(null);

    this.applicationsService.attendInterview(this.applicationId, interview.id).subscribe({
      next: (application) => {
        this.attendingInterviewId.set(null);
        this.application.set(application);
        this.actionMessage.set('Interview marked as attended.');
      },
      error: (error: unknown) => {
        this.attendingInterviewId.set(null);
        this.actionError.set(this.messageOf(error, 'Could not attend the interview.'));
      },
    });
  }

  isAttendable(status: string): boolean {
    return ['SCHEDULED', 'CONFIRMED', 'RESCHEDULED'].includes(status);
  }

  private load(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.applicationsService.get(this.applicationId).subscribe({
      next: (application) => {
        this.application.set(application);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.errorMessage.set(this.messageOf(error, 'Could not load this application.'));
      },
    });
  }

  private messageOf(error: unknown, fallback: string): string {
    return error instanceof ApiError ? error.message : fallback;
  }
}
