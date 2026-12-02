import { ErrorResponse } from './api-response.model';

export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;
  readonly body: ErrorResponse | null;

  constructor(
    status: number,
    message: string,
    fieldErrors: Record<string, string> = {},
    body: ErrorResponse | null = null,
  ) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
    this.body = body;
  }
}
