import { HttpErrorResponse } from '@angular/common/http';

/** Turns an HTTP error into a readable message (the backend sends { message: "..." }). */
export function errorMessage(err: HttpErrorResponse): string {
  if (err.status === 0) {
    return 'The server cannot be reached. Is the backend running?';
  }
  return err.error?.message ?? `Error ${err.status}`;
}
