import { Injectable, signal } from '@angular/core';

/**
 * Page state the editor chrome needs to reach.
 *
 * The topbar lives in `EditorLayout` while the authoring surface lives in the routed page,
 * so anything the chrome must drive — most importantly the preview step — cannot live in the
 * page component. Root-provided, so the layout and the page hold the same instance.
 */
@Injectable({ providedIn: 'root' })
export class EditorSessionService {
  readonly isPreviewVisible = signal(false);
  /** True while an edit-mode story is still being fetched. */
  readonly loading = signal(false);
  /** Set by the layout's picker, rendered by the page's cover section. */
  readonly coverUploading = signal(false);
  readonly coverError = signal<string | null>(null);

  showPreview() {
    this.isPreviewVisible.set(true);
  }

  backToEditor() {
    this.isPreviewVisible.set(false);
  }

  /**
   * Leaving the editor must not strand the page in preview mode, or the next story the
   * author opens would render the preview of the previous one.
   */
  reset() {
    this.isPreviewVisible.set(false);
    this.loading.set(false);
    this.coverUploading.set(false);
    this.coverError.set(null);
  }
}