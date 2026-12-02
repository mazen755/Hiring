import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '@core/tokens/api-url.token';
import { Page } from '@core/models/pagination.model';
import { Job, JobQuery } from '../models/job.model';

@Injectable({ providedIn: 'root' })
export class EmployeeJobsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(API_URL);

  search(query: JobQuery): Observable<Page<Job>> {
    let params = new HttpParams().set('page', query.page).set('size', query.size);
    if (query.q?.trim()) params = params.set('q', query.q.trim());
    if (query.location?.trim()) params = params.set('location', query.location.trim());
    if (query.employmentType) params = params.set('employmentType', query.employmentType);

    return this.http.get<Page<Job>>(`${this.apiUrl}/jobs`, { params });
  }

  getByProcessId(processId: number): Observable<Job> {
    return this.http.get<Job>(`${this.apiUrl}/jobs/${processId}`);
  }
}
