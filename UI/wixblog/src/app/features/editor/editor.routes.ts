import type { Routes } from '@angular/router';

import { unsavedChangesGuard } from '@core/routing/unsaved-changes.guard';

/**
 * Child routes for the editor feature.
 * Slice layout: pages/ components/ data/ services/ directives/ pipes/
 *
 * Mounted as the only child of EditorLayout, which owns the topbar chrome, so every path
 * here renders inside that shell.
 */
export const EDITOR_ROUTES: Routes = [
  {
    path: 'new-story',
    loadComponent: () => import('./pages/new-story.page').then((m) => m.NewStoryPage),
  },
  {
    path: 'p/:id/edit',
    canDeactivate: [unsavedChangesGuard],
    loadComponent: () => import('./pages/story-editor.page').then((m) => m.StoryEditorPage),
  },
  {
    path: 'p/:id/preview',
    loadComponent: () => import('./pages/story-preview.page').then((m) => m.StoryPreviewPage),
  },
];
