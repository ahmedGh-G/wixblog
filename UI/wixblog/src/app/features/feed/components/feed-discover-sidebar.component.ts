import { ChangeDetectionStrategy, Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HlmSeparatorImports } from '@spartan-ng/helm/separator';

import { FOOTER_LINKS } from '../data/feed-ui.data';
import { ReadingListPromo } from './reading-list-promo.component';
import { FeedStaffPicks } from './sections/feed-staff-picks.component';
import { FeedTrending } from './sections/feed-trending.component';
import { FeedTopics } from './sections/feed-topics.component';
import { FeedWhoToFollow } from './sections/feed-who-to-follow.component';

/**
 * The discovery rail beside the feed: staff picks, trending, topics, who-to-follow,
 * plus the reading-list promo and a small footer link list.
 */
@Component({
  selector: 'app-feed-discover-sidebar',
  imports: [
    FeedStaffPicks,
    FeedTrending,
    FeedTopics,
    FeedWhoToFollow,
    ReadingListPromo,
    HlmSeparatorImports,
    RouterLink,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <!--
      Structure matters here and is easy to get wrong:

      1. The row is a flex container with the default align-items: stretch, so this aside
         is as tall as the feed beside it. That tall box is the sticky containing block.
      2. The sticky element is the INNER div, not the aside. A sticky element can only be
         offset from its natural position, so it needs a parent taller than itself to have
         anywhere to travel.
      3. top is offset by the app shell's topbar height, so the rail tucks under the fixed
         header instead of disappearing behind it.
      4. No height cap and no overflow. An internal scroller turns the rail into its own
         scroll container, so the wheel stops driving the page.
    -->
    <aside class="hidden w-[21.5rem] shrink-0 flex-col self-stretch lg:flex" aria-label="Discover">
      <div class="sticky top-[var(--shell-topbar-h)] space-y-8">
        <app-feed-staff-picks />
        <app-feed-trending />
        <app-feed-topics />
        <app-feed-who-to-follow />

        @if (readingListVisible()) {
          <app-reading-list-promo (dismiss)="readingListVisible.set(false)" />
        }

        <div hlmSeparator></div>

        <nav aria-label="Footer">
          <ul class="flex flex-wrap gap-x-3 gap-y-1.5">
            @for (link of links; track link) {
              <li>
                <a routerLink="/" class="text-muted-foreground hover:text-foreground text-xs">
                  {{ link }}
                </a>
              </li>
            }
          </ul>
        </nav>
      </div>
    </aside>
  `,
  styles: [],
})
export class FeedDiscoverSidebar {
  protected readonly links = FOOTER_LINKS;
  protected readonly readingListVisible = signal(true);
}
