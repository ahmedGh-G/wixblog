import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { map } from 'rxjs';

import { UnsavedChangesAware } from '@core/routing/unsaved-changes.guard';

import { StoryEditor } from '../components/story-editor.component';
import { EditorStateService } from '../services/editor-state.service';

/**
 * Route wrapper for /p/:id/edit. Delegates every authoring concern to `StoryEditor` and
 * only owns the id binding and the post-submit navigation.
 */
@Component({
  selector: 'app-story-editor-page',
  imports: [StoryEditor],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (id()) {
      <app-story-editor
        mode="edit"
        [storyId]="id()"
        (published)="returnToStories()"
      />
    } @else {
      <p class="text-muted-foreground p-8">No story was requested.</p>
    }
  `,
  styles: [],
})
export class StoryEditorPage implements UnsavedChangesAware {
  /**
   * Read from the route rather than an `id` input: `withComponentInputBinding()` is not
   * registered, so route params are never bound to component inputs in this app.
   */
  protected readonly id = toSignal(
    inject(ActivatedRoute).paramMap.pipe(map((params) => params.get('id') ?? '')),
    { initialValue: '' },
  );

  private readonly state = inject(EditorStateService);
  private readonly router = inject(Router);

  protected returnToStories() {
    void this.router.navigate(['/me/stories']);
  }

  hasUnsavedChanges(): boolean {
    return this.state.hasUnsavedChanges();
  }
}