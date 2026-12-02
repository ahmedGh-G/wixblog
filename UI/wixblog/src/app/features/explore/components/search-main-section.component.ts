import {ChangeDetectionStrategy, Component, input, output, signal} from '@angular/core';
import {NgIcon, provideIcons} from '@ng-icons/core';
import {lucideChevronDown} from '@ng-icons/lucide';
import {PostCard} from '@shared/ui/card/src/lib/post-card.component';
import {TopicPill} from '@shared/components/topic-pill.component';

import {PersonCard} from '@shared/components/person-card.component';

import type {ExploreTopicMatch, SearchPerson, SearchPublication, SearchResult, SearchTab,} from '../data/search.data';
import {SearchFilterBar} from './search-filter-bar.component';

/**
 * `prototyping/explore/search/main-section.png`
 *
 * "Results for <query>", the filter bar, then the rows for the active tab. Stories use
 * <app-post-card variant="row"> from shared/ui/card rather than a bespoke component; that
 * component renders a category chip + reading time + bookmark where the reference shows a
 * publication chip, byline, date and clap counts — a deliberate trade for reuse over
 * pixel-exact fidelity.
 *
 * Every collection arrives pre-filtered from the page, so this component holds no search
 * logic of its own.
 */
@Component({
  selector: 'app-search-main-section',
  imports: [NgIcon, PostCard, SearchFilterBar, PersonCard, TopicPill],
  providers: [provideIcons({ lucideChevronDown })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section>
      <h1 class="text-3xl font-bold tracking-tight sm:text-4xl">Results for {{ query() }}</h1>

      <app-search-filter-bar
        class="mt-6 block"
        [active]="tab()"
        (activeChange)="tabChange.emit($event)"
      />

      @switch (tab()) {
        @case ('stories') {
          @for (result of results(); track result.id) {
            <app-post-card
              variant="row"
              [post]="result"
              [bookmarked]="bookmarkedIds().has(result.id)"
              (bookmarkToggle)="toggleBookmark($event)"
            />
          } @empty {
            <p class="text-muted-foreground border-border border-b py-10 text-center text-sm">
              No stories match this search.
            </p>
          }

          @if (results().length) {
            <div class="mt-8 text-center">
              <button
                type="button"
                class="text-brand hover:text-brand/80 text-sm font-medium transition-colors"
                (click)="showMore.update((v) => !v)"
              >
                {{ showMore() ? 'Show less' : 'Show more' }}
                <ng-icon
                  name="lucideChevronDown"
                  class="inline-block size-4 align-middle transition-transform"
                  [class.rotate-180]="showMore()"
                  aria-hidden="true"
                />
              </button>
            </div>
          }
        }

        @case ('topics') {
          <div class="flex flex-wrap gap-2 pt-6">
            @for (topic of topics(); track topic.slug) {
              <app-topic-pill [label]="topic.label" [slug]="topic.slug" />
            } @empty {
              <p
                class="text-muted-foreground w-full border-b border-border py-10 text-center text-sm"
              >
                No topics match this search.
              </p>
            }
          </div>
        }
        @case ('people') {
          @for (person of people(); track person.handle) {
            <app-person-card
              size="md"
              [name]="person.name"
              [blurb]="person.blurb"
              [avatarUrl]="person.avatarUrl"
              [following]="followingPeople().has(person.handle)"
              [bordered]="true"
              (followToggle)="toggleFollow(person.handle)"
            />
          } @empty {
            <p class="text-muted-foreground border-border border-b py-10 text-center text-sm">
              No people match this search.
            </p>
          }
        }
        @case ('publications') {
          @for (publication of publications(); track publication.name) {
            <div class="border-border flex items-center gap-4 border-b py-4">
              <img [src]="publication.avatarUrl" alt="" class="size-10 rounded-full object-cover" />
              <div class="min-w-0">
                <p class="truncate text-sm font-semibold">{{ publication.name }}</p>
                <p class="text-muted-foreground truncate text-sm">{{ publication.blurb }}</p>
              </div>
            </div>
          } @empty {
            <p class="text-muted-foreground border-border border-b py-10 text-center text-sm">
              No publications match this search.
            </p>
          }
        }

        @default {
          <p class="text-muted-foreground border-border border-b py-10 text-center text-sm">
            Lists are not searchable yet.
          </p>
        }
      }
    </section>
  `,
  styles: [],
})
export class SearchMainSection {
  readonly query = input('web');
  readonly results = input<readonly SearchResult[]>([]);
  readonly topics = input<readonly ExploreTopicMatch[]>([]);
  readonly people = input<readonly SearchPerson[]>([]);
  readonly publications = input<readonly SearchPublication[]>([]);

  /** Owned by the route, not by this component, so the URL is the single source of truth. */
  readonly tab = input<SearchTab>('stories');
  readonly tabChange = output<SearchTab>();

  protected readonly showMore = signal(false);
  protected readonly bookmarkedIds = signal<ReadonlySet<string>>(new Set());
  protected readonly followingPeople = signal<ReadonlySet<string>>(new Set());

  protected toggleFollow = (handle: string) =>
    this.followingPeople.update((set) => {
      const next = new Set(set);
      next.has(handle) ? next.delete(handle) : next.add(handle);
      return next;
    });

  protected toggleBookmark = (id: string) =>
    this.bookmarkedIds.update((set) => {
      const next = new Set(set);
      next.has(id) ? next.delete(id) : next.add(id);
      return next;
    });
}
