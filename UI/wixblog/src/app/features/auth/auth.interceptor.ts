import { HttpErrorResponse, type HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthStore } from '@core/auth/auth.store';
import { catchError, from, throwError } from 'rxjs';
import { Api } from '@core/service/api/api';
import { refreshtoken } from '@core/service/api/functions';
import { switchMap } from 'rxjs/operators';
import { Router } from '@angular/router';

/**
 * Global Authentication Interceptor.
 *
 * Automatically intercepts all outgoing HTTP server requests and attaches the active
 * Bearer JWT Access Token from the AuthStore if a session is present.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const store = inject(AuthStore);
  const api = inject(Api);
  const token = store.token();
  const refreshToken = store.refreshToken();
  const router = inject(Router);

  // Inject standard OAuth2 headers automatically for all secured API calls
  if (token && !req.url.includes('/auth/signin')) {
    req = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    });
  }
  return next(req).pipe(
    catchError((error) => {
      // 2. Intercept 401 Unauthorized errors (indicates token expired)
      if (error instanceof HttpErrorResponse && error.status === 401 && refreshToken) {
        // 3. Trigger the refresh token background handshake endpoint
        return from(api.invoke(refreshtoken, { body: { refreshToken } })).pipe(
          switchMap((refreshResponse) => {
            // Check that the backend successfully generated a fresh token pair
            if (!refreshResponse.accessToken) {
              throw new Error('Refresh response empty');
            }

            // 4. SUCCESS: Hydrate your AuthStore with the brand new Access Token
            store.setSession(
              refreshResponse.accessToken,
              refreshResponse.refreshToken || refreshToken, // Retain existing rolling token if backend omitted it
              store.user()!, // Maintain current user metadata profile details safely
            );

            // 5. RETRY: Clone the originally blocked request with the updated token header and retry it
            const retryReq = req.clone({
              setHeaders: {
                Authorization: `Bearer ${refreshResponse.accessToken}`,
              },
            });
            return next(retryReq);
          }),
          catchError((refreshError) => {
            // 6. TOTAL FAILURE: If the refresh token itself is expired or modified, force a logout
            store.clearSession();
            router.navigate(['/auth/login']);
            return throwError(() => refreshError);
          }),
        );
      }

      // If it's a standard error (404, 500, etc.), pass it directly to the calling component
      return throwError(() => error);
    }),
  );
};
