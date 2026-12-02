import type { Routes } from '@angular/router';

/**
 * Child routes for the settings feature.
 * Slice layout: pages/ components/ data/ services/ directives/ pipes/
 *
 * Mounted at `me/settings` under MainLayout. Only the Account tab is built for now; the
 * remaining five render as visibly disabled text until their slices are modelled.
 */
export const SETTINGS_ROUTES: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./pages/settings.page').then((m) => m.SettingsPage),
  },
];