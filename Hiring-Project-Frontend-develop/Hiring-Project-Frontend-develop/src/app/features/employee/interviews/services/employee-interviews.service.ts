import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map, of, switchMap } from 'rxjs';
import { InterviewView } from '../../applications/models/application.model';
import { EmployeeApplicationsService } from '../../applications/services/employee-applications.service';

export interface InterviewItem {
  applicationId: number;
  jobTitle: string;
  interview: InterviewView;
}

@Injectable({ providedIn: 'root' })
export class EmployeeInterviewsService {
  private readonly applicationsService = inject(EmployeeApplicationsService);

  listMine(): Observable<InterviewItem[]> {
    return this.applicationsService.list().pipe(
      switchMap((applications) => {
        if (applications.length === 0) return of([]);

        return forkJoin(
          applications.map((application) =>
            this.applicationsService.get(application.id).pipe(
              map((detail) =>
                detail.interviews.map((interview) => ({
                  applicationId: application.id,
                  jobTitle: application.jobTitle,
                  interview,
                })),
              ),
            ),
          ),
        ).pipe(map((groups) => groups.flat()));
      }),
    );
  }
}
