import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { map } from 'rxjs';

import { SearchDiscoverSection, SearchMainSection } from '@features/explore';
import { PATHS } from '@shared/paths';

import { SEARCH_PEOPLE, SEARCH_PUBLICATIONS, type SearchTab } from '../data/search.data';
import { searchStories, searchTopics } from '../data/search-results.data';

/**
 * `/search/stories?q=<query>` — see EXPLORE_ROUTES in ../explore.routes.ts.
 *
 * Two columns from `prototyping/explore/search/search-results-page.png`: results on the
 * left, the discover aside on the right, separated by a vertical hairline.
 *
 * The tab is a child route rather than local state, so each tab has a shareable URL and the
 * back button moves between tabs.
 */
@Component({
  selector: 'app-search-page',
  imports: [SearchMainSection, SearchDiscoverSection],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto w-full max-w-[1496.458px] px-6 py-8">
      <div class="grid gap-x-12 lg:grid-cols-[minmax(0,1fr)_22.5rem]">
        <app-search-main-section
          [query]="query()"
          [tab]="tab()"
          [results]="stories()"
          [topics]="topics()"
          [people]="people()"
          [publications]="publications()"
          (tabChange)="goToTab($event)"
        />

        <aside class="border-border lg:border-s lg:pl-8">
          <app-search-discover-section [query]="query()" />
        </aside>
      </div>
    </div>
  `,
  styles: [],
})
export class SearchPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly query = toSignal(
    this.route.queryParamMap.pipe(map((params) => params.get('q') ?? 'web')),
    { initialValue: 'web' },
  );

  /** Filtering lives in the data layer; the page only reads the query signal. */
  protected readonly stories = computed(() => searchStories(this.query()));
  protected readonly topics = computed(() => searchTopics(this.query()));

  protected readonly people = computed(() =>
    SEARCH_PEOPLE.filter((person) => person.name.toLowerCase().includes(this.query().toLowerCase())),
  );

  protected readonly publications = computed(() =>
    SEARCH_PUBLICATIONS.filter((publication) =>
      publication.name.toLowerCase().includes(this.query().toLowerCase()),
    ),
  );

  /** Supplied by each child route's `data`, so the page never parses its own URL. */
  protected readonly tab = toSignal(
    this.route.data.pipe(map((data) => data['tab'] ?? 'stories')),
    { initialValue: 'stories' },
  );

  /** The query is carried across tabs so switching never loses what was searched for. */
  protected goToTab(tab: SearchTab) {
    if (tab === this.tab()) return;

    void this.router.navigate([PATHS.search, tab], {
      queryParams: { q: this.query() },
      queryParamsHandling: 'merge',
    });
  }
}