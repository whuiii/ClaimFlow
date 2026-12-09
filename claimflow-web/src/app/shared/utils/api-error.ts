import { HttpErrorResponse } from '@angular/common/http';

export function getApiErrorMessage(
  error: unknown
): string {

  if (!(error instanceof HttpErrorResponse)) {

    return 'An unexpected error occurred.';
  }

  switch (error.status) {

    case 0:
      return 'Unable to connect to the server.';

    case 401:
      return 'Your authentication is no longer valid. Please sign in again.';

    case 403:
      return 'You do not have permission to perform this operation.';

    case 404:
      return 'The requested record could not be found.';

    case 409:
      return error.error?.message
        ?? 'The record has changed or the request conflicts with existing data.';

    case 400:
      return error.error?.message
        ?? 'Please check the information you entered.';

    default:
      return 'Unable to complete the request. Please try again.';
  }
}