import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { StoryEditor } from '../components/story-editor.component';

/**
 * Route wrapper for /new-story. All authoring behaviour lives in `StoryEditor` so this
 * page and `StoryEditorPage` cannot drift apart.
 */
@Component({
  selector: 'app-new-story-page',
  imports: [StoryEditor],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-story-editor mode="create" (published)="returnToStories()" />`,
  styles: [],
})
export class NewStoryPage {
  private readonly router = inject(Router);

  protected returnToStories() {
    void this.router.navigate(['/me/stories']);
  }
}