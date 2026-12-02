import type { Routes } from '@angular/router';

/**
 * Child routes for the auth feature, rendered inside AuthLayout.
 * Slice layout: pages/ components/ data/ services/
 *
 * The parent route in app.routes.ts carries guestGuard, so these pages only ever render
 * for a signed-out visitor.
 */
export const AUTH_ROUTES: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login.page').then((m) => m.LoginPage),
  },
  {
    path: 'register',
    loadComponent: () => import('./pages/register.page').then((m) => m.RegisterPage),
  },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  // { path: 'forgot-password', ... }, // [1.0]
  // { path: 'reset-password/:token', ... }, // [1.0]
  // { path: 'verify-email', ... }, // [1.1]
];
