import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideSearch, lucideX } from '@ng-icons/lucide';
import { RouterLink } from '@angular/router';
import { HlmInputGroupImports } from '@spartan-ng/helm/input-group';
import { TopicPill } from '@shared/components/topic-pill.component';

import {
  EXPLORE_TOPICS_SEARCH_PLACEHOLDER,
  RECOMMENDED_TOPICS,
  type ExploreTopic,
} from '../data/explore-topics.data';

/**
 * Heading + pill search field + recommended row
 * (`prototyping/exploer/exploer-topics-section.png`).
 *
 * Typing filters the recommended row in place. Pressing Enter submits, and the page owns
 * the navigation to /search — this component stays presentation only.
 */
import { PATHS } from '@shared/paths';

@Component({
  selector: 'app-explore-topics-search',
  imports: [NgIcon, HlmInputGroupImports, TopicPill],
  providers: [provideIcons({ lucideSearch, lucideX })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="mx-auto w-full max-w-2xl text-center">
      <h1 class="text-4xl font-bold tracking-tight text-balance sm:text-5xl">Explore topics</h1>

      <div class="mt-8">
        <label hlmInputGroup class="bg-muted/50 h-12 rounded-full border-0 px-5">
          <ng-icon
            name="lucideSearch"
            class="text-muted-foreground size-4 shrink-0"
            aria-hidden="true"
          />
          <input
            hlmInputGroupInput
            type="search"
            class="placeholder:text-muted-foreground h-full text-base"
            [placeholder]="placeholder()"
            [value]="query()"
            (input)="onInput($event)"
            (keydown.enter)="onSubmit()"
          />
          @if (query()) {
            <button
              type="button"
              class="text-muted-foreground hover:text-foreground shrink-0 rounded-full p-1 transition-colors"
              aria-label="Clear search"
              (click)="clear.emit()"
            >
              <ng-icon name="lucideX" class="size-4" aria-hidden="true" />
            </button>
          }
        </label>
      </div>

      <div class="mt-6 flex flex-wrap items-center justify-center gap-2">
        <span class="text-sm text-muted-foreground">Recommended:</span>

        @for (topic of filtered(); track topic.slug) {
          <app-topic-pill [label]="topic.label" [slug]="topic.slug" />
        } @empty {
          <span class="text-sm text-muted-foreground">No topics match "{{ query() }}".</span>
        }
      </div>
    </section>
  `,
  styles: [],
})
export class ExploreTopicsSearch {
  readonly recommended = input<readonly ExploreTopic[]>(RECOMMENDED_TOPICS);
  readonly placeholder = input(EXPLORE_TOPICS_SEARCH_PLACEHOLDER);

  /** Owned by the page so the taxonomy grid filters off the same signal. */
  readonly query = input.required<string>();
  /** The page owns the signal; the field reports changes back up. */
  readonly queryChange = output<string>();
  readonly clear = output<void>();
  /** Enter was pressed; the page decides where that goes. */
  readonly search = output<string>();

  protected readonly filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    if (!q) return this.recommended();
    return this.recommended().filter((t) => t.label.toLowerCase().includes(q));
  });

  protected topicPath = (slug: string) => PATHS.topic(slug);

  protected onInput = (event: Event) =>
    this.queryChange.emit((event.target as HTMLInputElement).value);

  /** An empty query would land on /search with its own default, so it is ignored here. */
  protected onSubmit() {
    const query = this.query().trim();
    if (query) this.search.emit(query);
  }
}
