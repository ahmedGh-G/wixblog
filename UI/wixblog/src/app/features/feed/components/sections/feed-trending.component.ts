import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { StoryTitleRow } from '@shared/components/story-title-row.component';

import type { TrendingEntry } from '../../data/feed-ui.data';
import { TRENDING } from '../../data/feed-ui.data';
import { FeedDiscoverHeading } from './feed-discover-heading.component';

/**
 * "Trending": the same story-row shape as Staff Picks, with the meta line carrying the
 * publication instead of a time when a tag is present.
 */
@Component({
  selector: 'app-feed-trending',
  imports: [FeedDiscoverHeading, StoryTitleRow],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section>
      <app-feed-discover-heading title="Trending on WixBlog" action="See all trending stories" />

      <div class="flex flex-col gap-4">
        @for (entry of entries(); track entry.title) {
          <app-story-title-row
            [title]="entry.title"
            [avatarUrl]="entry.publicationAvatar"
            [meta]="entry.tag ? entry.tag + ' · ' + entry.ago : entry.ago"
          />
        }
      </div>
    </section>
  `,
  styles: [],
})
export class FeedTrending {
  readonly entries = input<readonly TrendingEntry[]>(TRENDING);
}
