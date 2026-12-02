import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { PATHS } from '@shared/paths';

import { ExploreFooter } from '../components/explore-footer.component';
import { ExploreSuggestEdit } from '../components/explore-suggest-edit.component';
import { ExploreTaxonomyGrid } from '../components/explore-taxonomy-grid.component';
import { ExploreTopicsBar } from '../components/explore-topics-bar.component';
import { ExploreTopicsSearch } from '../components/explore-topics-search.component';
import { EXPLORE_TAXONOMY } from '../data/explore-taxonomy.data';

/**
 * `/explore-topics` â€” see EXPLORE_ROUTES in ../explore.routes.ts.
 *
 * Full-page composition of `prototyping/explore/`, top to bottom:
 *   1. the scrolling topic pill bar                     (topics-bar.png)
 *   2. heading, pill search, recommended row   (exploer-topics-section.png)
 *   3. the category â†’ subcategory â†’ tag grid  (explore-topics-fullpage.png)
 *   4. the "Suggest an edit" strip
 *   5. the footer link list
 *
 * The whole page lives in one centered 1496.458px column with 24px side gutters â€”
 * the content box measured off `explore-topics-fullpage.png`. `max-w` plus `mx-auto`
 * keeps it fluid: it fills narrower viewports and centers on wider ones.
 *
 * The query lives here to feed the search field only: the taxonomy grid is not filtered by
 * it, since searching now belongs to /search. Submitting lands on the Topics tab there.
 */
@Component({
  selector: 'app-explore-topics-page',
  imports: [
    ExploreTopicsBar,
    ExploreTopicsSearch,
    ExploreTaxonomyGrid,
    ExploreSuggestEdit,
    ExploreFooter,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto w-full max-w-[1496.458px] px-6 pt-6">
      <app-explore-topics-bar />

      <app-explore-topics-search
        class="mt-14 block"
        [query]="query()"
        (queryChange)="query.set($event)"
        (search)="runSearch($event)"
        (clear)="query.set('')"
      />

      <hr class="border-border mx-auto mt-14 w-full max-w-[1080px]" />

      <div class="mx-auto w-full max-w-[1080px]">
        <app-explore-taxonomy-grid class="mt-12 block" [categories]="categories" />

        <app-explore-suggest-edit class="mt-14 block" />
      </div>

      <app-explore-footer class="mt-14 block" />
    </div>
  `,
  styles: [],
})
export class ExploreTopicsPage {
  /** Held only to feed the search field; the grid below is not filtered by it. */
  protected readonly query = signal('');

  protected readonly categories = EXPLORE_TAXONOMY;

  private readonly router = inject(Router);

  protected runSearch(query: string) {
    void this.router.navigate([PATHS.search, 'topics'], { queryParams: { q: query } });
  }
}
