import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { StoryTitleRow } from '@shared/components/story-title-row.component';

import type { StaffPick } from '../../data/feed-ui.data';
import { STAFF_PICKS } from '../../data/feed-ui.data';
import { FeedDiscoverHeading } from './feed-discover-heading.component';

/** "Staff Picks": publication avatar, clamped title, relative time. */
@Component({
  selector: 'app-feed-staff-picks',
  imports: [FeedDiscoverHeading, StoryTitleRow],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section>
      <app-feed-discover-heading title="Staff Picks" action="See the full list" />

      <div class="flex flex-col gap-4">
        @for (pick of picks(); track pick.title) {
          <app-story-title-row
            [title]="pick.title"
            [avatarUrl]="pick.publicationAvatar"
            [meta]="pick.ago"
          />
        }
      </div>
    </section>
  `,
  styles: [],
})
export class FeedStaffPicks {
  readonly picks = input<readonly StaffPick[]>(STAFF_PICKS);
}