import { inject } from '@angular/core';
import { finalize } from 'rxjs';
import type { HttpInterceptorFn } from '@angular/common/http';

import { AppStore } from '@core/app.store';

let inFlight = 0;

export const loadingInterceptor: HttpInterceptorFn = (req, next) => {
  const app = inject(AppStore);

  // The login form renders its own pending state; a full-screen overlay would cover it.
  if (req.url.includes('/api/auth/')) return next(req);

  inFlight += 1;
  app.setLoading(true);

  return next(req).pipe(
    // Counting rather than a boolean, so one finishing request cannot drop the overlay
    // while others are still running.
    finalize(() => {
      inFlight = Math.max(0, inFlight - 1);
      if (inFlight === 0) app.setLoading(false);
    }),
  );
};