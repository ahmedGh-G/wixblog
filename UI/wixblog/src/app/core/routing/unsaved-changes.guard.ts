import type { CanDeactivateFn } from '@angular/router';

/**
 * Any component guarded by this must expose a `hasUnsavedChanges()` signal.
 * STUB: always permits navigation.
 */
export interface UnsavedChangesAware {
  hasUnsavedChanges(): boolean;
}

/**
 * Guards the edit page only. The create page is not guarded: an abandoned draft is not
 * data loss the author did not choose, and prompting on every exit there is noise.
 */
export const unsavedChangesGuard: CanDeactivateFn<UnsavedChangesAware> = (component) =>
  !component.hasUnsavedChanges() || confirm('You have unsaved changes. Leave without saving?');
