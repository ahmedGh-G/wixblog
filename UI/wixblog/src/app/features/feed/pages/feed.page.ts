import { ChangeDetectionStrategy, Component, inject, OnInit, signal } from '@angular/core';
import { BlogFeedStore, FEED_PAGE_SIZE } from '@shared/ui/card/src/lib/blog-feed.store';
import { HlmSkeletonImports } from '@spartan-ng/helm/skeleton';

import { FeedDiscoverSidebar } from '../components/feed-discover-sidebar.component';
import { FeedList } from '../components/feed-list.component';
import { FeedPromoBanner } from '../components/feed-promo-banner.component';
import { FeedTabs } from '../components/feed-tabs.component';
import { InfiniteScroll } from '../directives/infinite-scroll.directive';

@Component({
  selector: 'app-home-feed',
  imports: [
    FeedTabs,
    FeedList,
    FeedDiscoverSidebar,
    FeedPromoBanner,
    InfiniteScroll,
    HlmSkeletonImports,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-feed-promo-banner />
    <div class="flex justify-center gap-8 px-4 pt-6 lg:gap-16 lg:pr-16">
      <div class="w-full max-w-[37.5rem] shrink-0">
        <app-feed-tabs />

        <div aria-label="Feed">
          <app-feed-list
            [posts]="store.posts()"
            [loading]="store.isLoading()"
            [bookmarkedIds]="store.bookmarkedIds()"
            (bookmarkToggle)="store.toggleBookmark($event)"
          />

          @if (store.hasMore() && store.posts().length) {
            <div
              appInfiniteScroll
              [infiniteScrollDisabled]="store.isLoadingMore()"
              (infiniteScroll)="store.loadMore()"
              class="flex items-center gap-4 py-10"
              aria-hidden="true"
            >
              @if (store.isLoadingMore()) {
                <div hlmSkeleton class="h-3 w-40"></div>
              }
            </div>
          } @else if (store.posts().length) {
            <p class="text-muted-foreground py-10 text-center text-sm">You're all caught up.</p>
          }
        </div>
      </div>

      <app-feed-discover-sidebar />
    </div>
  `,
})
export class FeedPage implements OnInit {
  protected readonly store = inject(BlogFeedStore);

  protected readonly currentUserAvatar = signal<string | null>(null);

  ngOnInit() {
    this.store.load(FEED_PAGE_SIZE);
  }
}