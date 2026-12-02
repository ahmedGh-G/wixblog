import { computed, inject, Injectable, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { BlogApi } from './blog.api';
import { PostSummary } from './post-summary.model';

type Status = 'idle' | 'loading' | 'error';

/**
 * Shared by the initial load and every subsequent page. The mock source holds 31 posts, so
 * this yields three full pages plus a final short one, which is what marks the feed as
 * exhausted.
 */
export const FEED_PAGE_SIZE = 10;

/** Feature-scoped state (provided on the route). Dies when you leave /blog. */
@Injectable()
export class BlogFeedStore {
  readonly posts = signal<PostSummary[]>([]);
  readonly recommended = signal<PostSummary[]>([]);
  readonly trending = signal<PostSummary[]>([]);
  readonly bookmarkedIds = signal<ReadonlySet<string>>(new Set());
  readonly status = signal<Status>('idle');
  readonly featured = computed(() => this.posts()[0] ?? null);
  readonly rest = computed(() => this.posts().slice(1));
  readonly isLoading = computed(() => this.status() === 'loading');
  private api = inject(BlogApi);
  private toast = 'testservice';

  /** Page size used by the feed page's infinite scroll. */
  private readonly pageSize = FEED_PAGE_SIZE;
  private nextPage = 0;
  private readonly exhausted = signal(false);
  private readonly loadingMore = signal(false);

  /** True once the source has no further pages, so the sentinel can stop observing. */
  readonly hasMore = computed(() => !this.exhausted());
  readonly isLoadingMore = this.loadingMore.asReadonly();

  isBookmarked = (id: string) => this.bookmarkedIds().has(id);

  /**
   * `size` is forwarded to the API page size. The mock's own default is 8, which is
   * short of a full Medium-style feed, so callers that render the whole feed pass an
   * explicit size instead of the mock defaulting under them.
   */
  load(size?: number) {
    this.status.set('loading');
    this.nextPage = 0;
    this.exhausted.set(false);
    forkJoin({
      posts: size === undefined ? this.api.feed() : this.api.feed(0, size),
      recommended: this.api.recommended(),
      trending: this.api.trending(),
    }).subscribe({
      next: (r) => {
        this.posts.set(r.posts);
        this.recommended.set(r.recommended);
        this.trending.set(r.trending);
        this.status.set('idle');
        // This consumed page 0, so paging resumes at 1. Leaving it at 0 would make the
        // first scroll refetch the page already on screen, dedupe it away, and appear to
        // do nothing.
        this.nextPage = 1;
      },
      error: () => {
        this.status.set('error');
        /* this.toast.error('Could not load your feed');*/
      },
    });
  }

  /**
   * Appends the next page. Guarded against concurrent calls, because an
   * IntersectionObserver can fire repeatedly while the same page is still in flight and a
   * second request would duplicate every row it returned.
   *
   * A short page means the source is exhausted; there is no total count to compare against.
   */
  loadMore(): void {
    if (this.loadingMore() || this.exhausted()) return;

    this.loadingMore.set(true);
    this.api.feed(this.nextPage, this.pageSize).subscribe({
      next: (page) => {
        this.posts.update((current) => {
          const seen = new Set(current.map((p) => p.id));
          return [...current, ...page.filter((p) => !seen.has(p.id))];
        });

        this.nextPage += 1;
        if (page.length < this.pageSize) this.exhausted.set(true);
        this.loadingMore.set(false);
      },
      error: () => {
        // Stop rather than retry on every scroll tick, which would hammer a failing API.
        this.exhausted.set(true);
        this.loadingMore.set(false);
      },
    });
  }
  /** Optimistic: update the UI first, roll back if the API fails. */
  toggleBookmark(id: string) {
    const was = this.isBookmarked(id);
    this.setBookmarked(id, !was);
    this.api.setBookmark(id, !was).subscribe({
      error: () => {
        this.setBookmarked(id, was);
        /*this.toast.error('Could not update bookmark');*/
      },
    });
  }

  private setBookmarked(id: string, on: boolean) {
    this.bookmarkedIds.update((s) => {
      const next = new Set(s);
      if (on) next.add(id);
      else next.delete(id);
      return next;
    });
  }
}
