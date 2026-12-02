import { ChangeDetectionStrategy, Component, input, signal } from '@angular/core';

import { PersonCard } from '@shared/components/person-card.component';

import { SUGGESTED_AUTHORS, type SuggestedAuthor } from '../../data/feed-ui.data';
import { FeedDiscoverHeading } from './feed-discover-heading.component';

/** "Who to follow": small variant of the shared person card. */
@Component({
  selector: 'app-feed-who-to-follow',
  imports: [FeedDiscoverHeading, PersonCard],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section>
      <app-feed-discover-heading title="Who to follow" action="See more suggestions" />

      <div class="flex flex-col gap-4">
        @for (author of authors(); track author.name) {
          <app-person-card
            size="sm"
            [name]="author.name"
            [blurb]="author.tagline"
            [avatarUrl]="author.avatarUrl"
            [following]="isFollowing(author)"
            (followToggle)="toggle(author)"
          />
        }
      </div>
    </section>
  `,
  styles: [],
})
export class FeedWhoToFollow {
  readonly authors = input<readonly SuggestedAuthor[]>(SUGGESTED_AUTHORS);

  private readonly overrides = signal<ReadonlyMap<string, boolean>>(new Map());

  /** Seeded from the data file, then overridden locally as the user clicks. */
  protected isFollowing = (a: SuggestedAuthor) => this.overrides().get(a.name) ?? a.following;

  protected toggle = (a: SuggestedAuthor) =>
    this.overrides.update((map) => {
      const next = new Map(map);
      next.set(a.name, !this.isFollowing(a));
      return next;
    });
}
