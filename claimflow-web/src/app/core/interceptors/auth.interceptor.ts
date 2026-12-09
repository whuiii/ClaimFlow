import { inject } from '@angular/core';

import {
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';

import {
  catchError,
  throwError
} from 'rxjs';

import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn =
  (request, next) => {

    // Only attach authentication to our own API.

    if (!request.url.startsWith('/api/')) {

      return next(request);
    }

    const auth = inject(AuthService);

    const authorization =
      auth.getAuthorizationHeader();

    let authenticatedRequest = request;

    // Preserve explicit credentials supplied by login().

    if (
      authorization &&
      !request.headers.has('Authorization')
    ) {

      authenticatedRequest = request.clone({

        setHeaders: {

          Authorization: authorization
        }
      });
    }

    return next(authenticatedRequest).pipe(

      catchError((error: unknown) => {

        if (
          error instanceof HttpErrorResponse &&
          error.status === 401 &&
          auth.isAuthenticated()
        ) {

          auth.logout();
        }

        return throwError(() => error);
      })
    );
  };