import type { Routes } from '@angular/router';

/**
 * Child routes for the profile feature.
 * Slice layout: pages/ components/ data/ services/ directives/ pipes/
 *
 * Mounted behind `profileMatcher`, which consumes only the leading `/@username` segment and
 * republishes `username` in `posParams`, so the page reads it from the param map rather than
 * from an input (this app does not register `withComponentInputBinding`).
 */
export const PROFILE_ROUTES: Routes = [
  /*{
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./pages/profile.page').then((m) => m.ProfilePage),
  },*/
  {
    path: 'about',
    loadComponent: () => import('./pages/profile-about.page').then((m) => m.ProfileAboutPage),
  },
];
