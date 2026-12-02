import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthStore } from '@core/auth/auth.store';

export const authGuard: CanActivateFn = (route, state) => {
  const store = inject(AuthStore);
  const router = inject(Router);

  // If the store initializes or re-reads the token correctly, grant entry
  if (store.isAuthenticated()) {
    return true;
  }

  // No token found or token empty - block route and send to login
  return router.createUrlTree(['/auth/login']);
};
