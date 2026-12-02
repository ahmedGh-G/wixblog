import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, from, Observable, tap, throwError } from 'rxjs';
import { Api } from '@core/service/api/api';
import { AuthStore } from '@core/auth/auth.store';
import { LoginRequest } from '@core/service/api/models/login-request';
import { JwtResponse } from '@core/service/api/models/jwt-response';
import { authenticateUser, registerUser } from '@core/service/api/functions';
import { PATHS } from '@shared/paths';
import { RegisterRequest } from '@core/service/api/models/register-request';

@Injectable({
  providedIn: 'root',
})
export class AuthFacadeService {
  private api = inject(Api);
  private store = inject(AuthStore);
  private router = inject(Router);

  login(credentials: LoginRequest): Observable<JwtResponse> {
    return from(this.api.invoke(authenticateUser, { body: credentials })).pipe(
      tap((response: JwtResponse) => {
        // 1. Enforce that token must be present before continuing
        if (!response.token) {
          throw new Error('Authentication response did not contain a valid JWT access token.');
        }

        // 2. Pass it strictly as a string
        this.store.setSession(response.token, response.refreshToken || null, {
          id: response.id!, // Use ! if it is optional in your generated model but mandatory in your store
          username: response.username!,
          email: response.email!,
          roles: response.roles!,
        });

        this.router.navigate([PATHS.home]);
      }),
      catchError((error: any) => {
        return throwError(() => error);
      }),
    );
  }

  logout(): void {
    this.store.clearSession();
    this.router.navigate(['/auth/login']);
  }

  register(signUpData: RegisterRequest): Observable<any> {
    return from(this.api.invoke(registerUser, { body: signUpData })).pipe(
      tap(() => {
        // Success side effect: Auto-route them to the login screen immediately
        this.router.navigate(['/auth/login']);
      }),
      catchError((error) => {
        return throwError(() => error);
      }),
    );
  }
}
