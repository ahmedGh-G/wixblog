import type { Routes } from '@angular/router';

/**
 * Child routes for the my-stories feature.
 * Slice layout: pages/ components/ data/ services/ directives/ pipes/
 */
export const MY_STORIES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/my-stories.page').then((m) => m.MyStoriesPage),
  },
];