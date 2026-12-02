import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map, of, switchMap } from 'rxjs';
import {
  AssessmentView,
} from '../../applications/models/application.model';
import { EmployeeApplicationsService } from '../../applications/services/employee-applications.service';

export interface AssessmentItem {
  applicationId: number;
  jobTitle: string;
  assessment: AssessmentView;
}

@Injectable({ providedIn: 'root' })
export class EmployeeAssessmentsService {
  private readonly applicationsService = inject(EmployeeApplicationsService);

  listMine(): Observable<AssessmentItem[]> {
    return this.applicationsService.list().pipe(
      switchMap((applications) => {
        if (applications.length === 0) return of([]);

        return forkJoin(
          applications.map((application) =>
            this.applicationsService.get(application.id).pipe(
              map((detail) =>
                detail.assessments.map((assessment) => ({
                  applicationId: application.id,
                  jobTitle: application.jobTitle,
                  assessment,
                })),
              ),
            ),
          ),
        ).pipe(map((groups) => groups.flat()));
      }),
    );
  }
}
