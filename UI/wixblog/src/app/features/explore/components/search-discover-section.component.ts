import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { SEARCH_FOOTER_LINKS, SEARCH_PEOPLE, SEARCH_PUBLICATIONS } from '../data/search.data';
import { SEARCH_TOPIC_PILLS, searchTopics } from '../data/search-results.data';
import { PersonCard } from '@shared/components/person-card.component';
import { TopicPill } from '@shared/components/topic-pill.component';

/**
 * `prototyping/explore/search/discover-section.png`
 *
 * Topics / People / Publications matching the query, each block separated by a
 * hairline, then the footer link list.
 *
 * Topic pills link to the topic page like everywhere else in explore. People and
 * publications carry a Follow button that toggles locally â€” there is no auth service
 * yet, so nothing persists.
 */
import { PATHS } from '@shared/paths';

@Component({
  selector: 'app-search-discover-section',
  imports: [RouterLink, PersonCard, TopicPill],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h2 class="text-sm font-semibold">Topics matching {{ query() }}</h2>

    <div class="mt-4 flex flex-wrap gap-2">
      @for (topic of visibleTopics(); track topic.slug) {
        <app-topic-pill
          [label]="topic.label"
          [slug]="topic.slug"
          [selected]="topic.selected"
          [showIcon]="true"
        />
      }
    </div>

    <p class="text-muted-foreground hover:text-foreground mt-4 text-sm transition-colors">
      See all
    </p>

    <hr class="border-border my-6" />

    <h2 class="text-sm font-semibold">People matching {{ query() }}</h2>

    <div class="mt-4 space-y-4">
      @for (person of people; track person.handle) {
        <app-person-card
          size="md"
          [name]="person.name"
          [blurb]="person.blurb"
          [avatarUrl]="person.avatarUrl"
          [following]="following().has(person.handle)"
          (followToggle)="toggleFollow(person.handle)"
        />
      }
    </div>

    <p class="text-muted-foreground hover:text-foreground mt-4 text-sm transition-colors">
      See all
    </p>

    <hr class="border-border my-6" />

    <h2 class="text-sm font-semibold">Publications matching {{ query() }}</h2>

    <div class="mt-4 space-y-4">
      @for (pub of publications; track pub.name) {
        <app-person-card
          size="md"
          [name]="pub.name"
          [blurb]="'Publication — ' + pub.blurb"
          [avatarUrl]="pub.avatarUrl"
          [following]="following().has(pub.name)"
          (followToggle)="toggleFollow(pub.name)"
        />
      }
    </div>

    <p class="text-muted-foreground hover:text-foreground mt-4 text-sm transition-colors">
      See all
    </p>

    <hr class="border-border my-6" />

    <ul class="flex flex-wrap gap-x-4 gap-y-1.5">
      @for (link of footerLinks; track link.label) {
        <li>
          <a
            [routerLink]="link.path"
            class="text-muted-foreground hover:text-foreground text-xs transition-colors"
          >
            {{ link.label }}
          </a>
        </li>
      }
    </ul>
  `,
  styles: [],
})
export class SearchDiscoverSection {
  readonly query = input('web');
  readonly topics = input(SEARCH_TOPIC_PILLS);

  /** The aside's topic list follows the same query as the main section. */
  protected readonly visibleTopics = computed(() =>
    this.topics().length === SEARCH_TOPIC_PILLS.length ? searchTopics(this.query()) : this.topics(),
  );

  protected readonly people = SEARCH_PEOPLE;
  protected readonly publications = SEARCH_PUBLICATIONS;
  protected readonly footerLinks = SEARCH_FOOTER_LINKS;
  protected readonly PATHS = PATHS;

  protected readonly following = signal<ReadonlySet<string>>(new Set());

  protected toggleFollow = (key: string) =>
    this.following.update((set) => {
      const next = new Set(set);
      next.has(key) ? next.delete(key) : next.add(key);
      return next;
    });
}
