import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  computed,
  DestroyRef,
  effect,
  ElementRef,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideChevronLeft, lucideChevronRight } from '@ng-icons/lucide';
import { HlmButtonImports } from '@spartan-ng/helm/button';

import {TopicPill} from '@shared/components/topic-pill.component';

import {EXPLORE_TOPIC_BAR_ITEMS, type ExploreTopic} from '../data/explore-topics.data';

/**
 * The horizontal topic bar (`prototyping/explore/topics-bar.png`).
 *
 * ## Contents
 * Topic pills overflowing sideways inside a single 27.986px row — the height measured off
 * the screenshot, which is why the pills render `dense`. Each pill past the first carries
 * its own `+` glyph from `TopicPill`, which is what separates them.
 * The first pill is "Explore topics": the page itself, so it renders as the active pill
 * (filled, with a compass glyph) rather than a link. Every later pill links to its topic.
 * The active state comes from position, not from the data, so the two cannot drift apart.
 *
 * ## Scrolling
 * The row is a native horizontal scroller, so a trackpad or touch drag works on its own.
 * The two arrows sit outside it as siblings — not floating over the ends — so they stay
 * legible and clickable instead of covering the first and last pill. They nudge the row
 * by one viewport per click, are always in the DOM, and fade to 30% opacity at each end,
 * so the layout does not shift as the scroll range runs out.
 */
@Component({
  selector: 'app-explore-topics-bar',
  imports: [NgIcon, TopicPill, HlmButtonImports],
  providers: [provideIcons({ lucideChevronLeft, lucideChevronRight })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex items-center gap-1">
      <button
        type="button"
        hlmBtn
        variant="ghost"
        size="icon"
        class="text-muted-foreground hover:text-foreground size-8 shrink-0 rounded-full disabled:pointer-events-none disabled:opacity-30"
        aria-label="Scroll topics back"
        [disabled]="!canScrollBack()"
        (click)="page(-1)"
      >
        <ng-icon name="lucideChevronLeft" class="size-4" aria-hidden="true" />
      </button>

      <div
        #scroller
        class="flex flex-1 items-center gap-1.5 overflow-x-auto scroll-smooth [scrollbar-width:none] [&::-webkit-scrollbar]:hidden"
        role="navigation"
        aria-label="Topic categories"
        (scroll)="measure()"
      >
        @for (item of items(); track item.slug; let first = $first) {
          <app-topic-pill
            [label]="item.label"
            [slug]="item.slug"
            [active]="first"
            [showIcon]="!first"
            [dense]="true"
          />
        }
      </div>

      <button
        type="button"
        hlmBtn
        variant="ghost"
        size="icon"
        class="text-muted-foreground hover:text-foreground size-8 shrink-0 rounded-full disabled:pointer-events-none disabled:opacity-30"
        aria-label="Scroll topics forward"
        [disabled]="!canScrollForward()"
        (click)="page(1)"
      >
        <ng-icon name="lucideChevronRight" class="size-4" aria-hidden="true" />
      </button>
    </div>
  `,
  styles: [],
})
export class ExploreTopicsBar {
  readonly items = input<readonly ExploreTopic[]>(EXPLORE_TOPIC_BAR_ITEMS);

  private readonly scroller = viewChild.required<ElementRef<HTMLElement>>('scroller');

  /**
   * The three numbers the arrow states are derived from, kept in one signal so a single
   * measurement can never publish a half-updated set.
   */
  private readonly metrics = signal({ scrollLeft: 0, viewport: 0, scrollWidth: 0 });

  protected readonly canScrollBack = computed(() => this.metrics().scrollLeft > 1);

  protected readonly canScrollForward = computed(() => {
    const { scrollLeft, viewport, scrollWidth } = this.metrics();
    return scrollLeft + viewport < scrollWidth - 1;
  });

  constructor() {
    afterNextRender(() => this.observeResize());
    // The pill list is an input, so it can change length without the box resizing.
    effect(() => {
      this.items();
      this.measure();
    });
  }

  /** `direction` is -1 for back and +1 for forward; both move exactly one viewport. */
  protected page = (direction: -1 | 1) => {
    const { viewport } = this.metrics();
    if (!viewport) return;

    this.scroller().nativeElement.scrollBy({ left: direction * viewport, behavior: 'smooth' });
  };

  protected measure = () => {
    const el = this.scroller()?.nativeElement;
    if (!el) return;

    this.metrics.set({
      scrollLeft: el.scrollLeft,
      viewport: el.clientWidth,
      scrollWidth: el.scrollWidth,
    });
  };

  /**
   * Fonts and images land after first paint and change how wide the pills are, so the
   * scroll range is re-read whenever the scroller is resized rather than only on scroll.
   */
  private observeResize() {
    const observer = new ResizeObserver(() => this.measure());
    observer.observe(this.scroller().nativeElement);
    inject(DestroyRef).onDestroy(() => observer.disconnect());
  }
}
