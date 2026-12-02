import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiError } from '../models/api-error.model';
import { ErrorResponse } from '../models/api-response.model';

export const errorInterceptor: HttpInterceptorFn = (request, next) =>
  next(request).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        return throwError(() => toApiError(error));
      }
      return throwError(() => error);
    }),
  );

function toApiError(error: HttpErrorResponse): ApiError {
  const body = error.error as Partial<ErrorResponse> | string | null;

  if (body && typeof body === 'object' && typeof body.message === 'string') {
    return new ApiError(
      error.status,
      body.message,
      body.fieldErrors ?? {},
      body as ErrorResponse,
    );
  }

  const message =
    typeof body === 'string' && body.trim().length > 0
      ? body
      : error.message || `Request failed with status ${error.status}`;

  return new ApiError(error.status, message);
}
