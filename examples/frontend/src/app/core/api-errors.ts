import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from './models';

/**
 * Turns any HTTP error into one sentence the user can read.
 * The backend sends {status, message, fieldErrors, ...} for 400, 404 and 409.
 */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Cannot reach the backend. Is it running on http://localhost:8080?';
    }
    const body = err.error as Partial<ApiError> | null;
    if (body?.message) {
      return body.message; // e.g. "No copies of 'Pan Tadeusz' are available"
    }
    return `Request failed (${err.status} ${err.statusText})`;
  }
  return 'Unexpected error';
}

/** Field errors of a 400 response, e.g. {title: "title is required"}; empty object otherwise. */
export function fieldErrors(err: unknown): Record<string, string> {
  if (err instanceof HttpErrorResponse && err.status === 400) {
    return (err.error as Partial<ApiError> | null)?.fieldErrors ?? {};
  }
  return {};
}
