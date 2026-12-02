import { APP_INITIALIZER, ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';

// Core State Stores
import { authInterceptor } from '@features/auth/auth.interceptor';

export function initializeAppFactory(): () => Promise<boolean> {
  return () => {
    // 1. Locate your unique index.html outer splash wrapper structure
    // Note: Guard against document being undefined (e.g., during SSR/testing)
    if (typeof document === 'undefined') {
      return Promise.resolve(true);
    }

    const splashScreenElement = document.getElementById('app-init-splash');

    if (splashScreenElement) {
      // 2. Instead of a slow fade transition, remove it immediately
      // since client-side hydration happens in less than 5 milliseconds!
      splashScreenElement.remove();
    }

    // 4. Complete bootstrapping initialization instantly
    return Promise.resolve(true);
  };
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor])),
    {
      provide: APP_INITIALIZER,
      useFactory: initializeAppFactory,
      multi: true,
    },
  ],
};
