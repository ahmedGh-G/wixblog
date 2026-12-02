import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';

import { EditorTopbar } from '@features/editor/components/editor-topbar.component';
import { EditorSessionService } from '@features/editor/data/editor-session.service';
import { EditorApiService } from '@features/editor/services/editor-api.service';
import { EditorStateService } from '@features/editor/services/editor-state.service';

/**
 * Matches the read-only preview route only. Anchored so a story id that merely contains
 * the word "preview" cannot hide the chrome on an editing route.
 */
const PREVIEW_ROUTE = /\/p\/[^/]+\/preview\/?$/;

/**
 * Distraction-free writing surface (routes branch ②).
 * Guarded by authGuard + permissionGuard('post:write') at the parent route.
 *
 * The topbar is chrome, so it lives here rather than inside every authoring page. It owns
 * the two things that reach across the page boundary: the preview step, and the cover
 * picker, whose menu entry is part of the post-settings chrome rather than the document.
 *
 * The preview route is the exception — it renders a finished article, so the editing
 * chrome would be meaningless there.
 */
@Component({
  selector: 'app-editor-layout',
  imports: [RouterOutlet, EditorTopbar],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex min-h-dvh flex-col bg-background text-foreground">
      @if (showChrome()) {
        <app-editor-topbar
          [publishDisabled]="!canPublish()"
          [publishDisabledReason]="publishBlockedReason()"
          (publish)="session.showPreview()"
          (changeCoverImage)="pickCoverImage()"
        />
      }

      <main class="flex-1">
        <router-outlet />
      </main>
    </div>
  `,
  styles: [],
})
export class EditorLayout {
  protected readonly session = inject(EditorSessionService);
  private readonly state = inject(EditorStateService);
  private readonly api = inject(EditorApiService);
  private readonly router = inject(Router);

  /** A draft needs a title and real content, and must not still be loading a previous one. */
  protected readonly canPublish = computed(
    () => !this.session.loading() && this.state.isValidForPublishing(),
  );

  protected readonly publishBlockedReason = computed(() => {
    if (this.canPublish()) return null;
    if (this.session.loading()) return 'Loading your story…';
    if (!this.state.title().trim()) return 'Give your story a title first';
    return 'Add some content before finishing your story';
  });

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  /**
   * Hidden on the read-only preview route and while the in-app preview step is showing.
   * The preview is a finished article, so the editing chrome is meaningless in both cases
   * — and the preview's own toolbar already carries the way back to the editor.
   */
  protected readonly showChrome = computed(
    () => !PREVIEW_ROUTE.test(this.url()) && !this.session.isPreviewVisible(),
  );

  /**
   * The menu lives in the chrome, so the picker does too. Only the URL handling crosses
   * the boundary; the page renders the skeleton and the failure from the session signals.
   */
  private pickCoverImage() {
    const picker = document.createElement('input');
    picker.type = 'file';
    picker.accept = 'image/*';

    picker.onchange = async () => {
      const file = picker.files?.[0];
      if (!file) return;

      this.session.coverUploading.set(true);
      this.session.coverError.set(null);

      try {
        const uploaded = await this.api.uploadCoverImage(file);
        this.state.setCoverImage(uploaded.coverImageUrl);
      } catch {
        this.session.coverError.set('Could not upload that cover image.');
      } finally {
        this.session.coverUploading.set(false);
      }
    };

    picker.click();
  }
}
