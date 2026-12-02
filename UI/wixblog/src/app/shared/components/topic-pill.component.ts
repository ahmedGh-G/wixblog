import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideCheck, lucideCompass, lucidePlus } from '@ng-icons/lucide';
import { RouterLink } from '@angular/router';
import { HlmItemImports } from '@spartan-ng/helm/item';

import { PATHS } from '@shared/paths';

/**
 * `app-topic-pill` — the topic chip used wherever a topic is offered as a pill.
 *
 * Built on the shared `hlm-item` row primitive so the pill and the person row share one
 * spacing and radius source, and applied to the anchor itself so the whole chip stays a
 * real link rather than a click handler on a div.
 *
 * Used by the search discover aside, the search Topics tab, the explore-topics
 * recommended row, and the /explore-topics category bar.
 */
@Component({
  selector: 'app-topic-pill',
  imports: [RouterLink, NgIcon, HlmItemImports],
  providers: [provideIcons({ lucideCheck, lucideCompass, lucidePlus })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (active()) {
      <span hlmItem size="xs" [class]="classes()" aria-current="page">
        <ng-icon name="lucideCompass" class="size-3" aria-hidden="true" />
        {{ label() }}
      </span>
    } @else {
      <a hlmItem size="xs" [routerLink]="link()" [class]="classes()">
        @if (showIcon()) {
          <ng-icon
            [name]="selected() ? 'lucideCheck' : 'lucidePlus'"
            class="size-3.5"
            aria-hidden="true"
          />
        }
        {{ label() }}
      </a>
    }
  `,
  styles: [],
})
export class TopicPill {
  readonly label = input.required<string>();
  /** Omit for a topic that has no page yet, which renders the label without a link. */
  readonly slug = input<string | null>(null);
  readonly selected = input(false);
  /** The check/plus affordance appears only where a topic can be toggled. */
  readonly showIcon = input(false);
  /** Marks the pill as the current page: filled, and rendered as a span rather than a link. */
  readonly active = input(false);
  /**
   * Collapses the pill to the 27.986px / 13px metrics measured off the topics-bar
   * screenshot, so the category bar keeps its specified height.
   */
  readonly dense = input(false);

  protected readonly link = () => (this.slug() ? PATHS.topic(this.slug()!) : []);

  protected readonly classes = computed(() =>
    [
      // `w-auto`/`flex-nowrap` undo hlm-item's `w-full flex-wrap`, which would otherwise
      // make the pill claim the whole scroller width and wrap its label out of its box.
      'w-auto shrink-0 flex-nowrap gap-1.5 rounded-full whitespace-nowrap transition-colors font-normal',
      this.dense() ? 'h-[27.986px] py-0 pr-3.5 pl-1 text-[13px] font-medium' : 'text-sm',
      this.active()
        ? 'bg-primary text-primary-foreground border-transparent'
        : 'border-border text-muted-foreground hover:text-foreground hover:bg-muted',
    ].join(' '),
  );
}
