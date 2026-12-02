import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '@core/tokens/api-url.token';
import {
  ApplicationDetail,
  ApplicationSummary,
  CreateApplicationRequest,
  CvUploadResponse,
} from '../models/application.model';

@Injectable({ providedIn: 'root' })
export class EmployeeApplicationsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(API_URL);

  list(): Observable<ApplicationSummary[]> {
    return this.http.get<ApplicationSummary[]>(`${this.apiUrl}/applications`);
  }

  get(applicationId: number): Observable<ApplicationDetail> {
    return this.http.get<ApplicationDetail>(`${this.apiUrl}/applications/${applicationId}`);
  }

  create(request: CreateApplicationRequest): Observable<ApplicationDetail> {
    return this.http.post<ApplicationDetail>(`${this.apiUrl}/applications`, request);
  }

  uploadCv(applicationId: number, file: File): Observable<CvUploadResponse> {
    const body = new FormData();
    body.append('cv', file);
    return this.http.post<CvUploadResponse>(`${this.apiUrl}/applications/${applicationId}/cv`, body);
  }

  downloadCv(applicationId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/applications/${applicationId}/cv`, {
      responseType: 'blob',
    });
  }

  completeAssessment(
    applicationId: number,
    assessmentId: number,
    submission: string,
  ): Observable<ApplicationDetail> {
    return this.http.post<ApplicationDetail>(
      `${this.apiUrl}/applications/${applicationId}/assessments/${assessmentId}/complete`,
      { submission },
    );
  }

  attendInterview(applicationId: number, interviewId: number): Observable<ApplicationDetail> {
    return this.http.post<ApplicationDetail>(
      `${this.apiUrl}/applications/${applicationId}/interviews/${interviewId}/attend`,
      null,
    );
  }
}
